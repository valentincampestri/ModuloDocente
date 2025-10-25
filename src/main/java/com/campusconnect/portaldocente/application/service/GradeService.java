package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.*;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.Calificacion;
import com.campusconnect.portaldocente.domain.model.Curso;
import com.campusconnect.portaldocente.domain.model.Evaluacion;
import com.campusconnect.portaldocente.domain.model.RegistroIdempotencia;
import com.campusconnect.portaldocente.domain.model.RolDocente;
import com.campusconnect.portaldocente.domain.model.TipoEvaluacion;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.CalificacionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.EvaluacionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroIdempotenciaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GradeService {

    private static final Logger log = LoggerFactory.getLogger(GradeService.class);
    private static final Set<RolDocente> WRITE_ROLES = EnumSet.of(RolDocente.TITULAR);
    private static final int MIN_GRADE = 0;
    private static final int MAX_GRADE = 10;
    private static final int MAX_GRADES_PER_REQUEST = 500;
    private static final String IDEMPOTENCY_SCOPE_PREFIX = "GRADE_PUBLISH:";

    private final TeacherContext teacherContext;
    private final CourseAccessService courseAccessService;
    private final EvaluacionRepository evaluacionRepository;
    private final CalificacionRepository calificacionRepository;
    private final RegistroIdempotenciaRepository idempotenciaRepository;
    private final DomainEventPublisher eventPublisher;
    private final PortalDocenteProperties portalProperties;

    public GradeService(TeacherContext teacherContext,
                        CourseAccessService courseAccessService,
                        EvaluacionRepository evaluacionRepository,
                        CalificacionRepository calificacionRepository,
                        RegistroIdempotenciaRepository idempotenciaRepository,
                        DomainEventPublisher eventPublisher,
                        PortalDocenteProperties portalProperties) {
        this.teacherContext = teacherContext;
        this.courseAccessService = courseAccessService;
        this.evaluacionRepository = evaluacionRepository;
        this.calificacionRepository = calificacionRepository;
        this.idempotenciaRepository = idempotenciaRepository;
        this.eventPublisher = eventPublisher;
        this.portalProperties = portalProperties;
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getAssessments(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignment(teacherId, courseId);
        return evaluacionRepository.findByCursoId(courseId).stream()
                .sorted(Comparator.comparing(Evaluacion::getFecha))
                .map(eval -> new AssessmentDto(eval.getAssessmentId(), eval.getCursoId(), eval.getTipo(), eval.getFecha()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<GradeDto> getGrades(Long assessmentId) {
        Evaluacion evaluacion = requireEvaluacion(assessmentId);
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignment(teacherId, evaluacion.getCursoId());
        return calificacionRepository.findByAssessmentId(assessmentId).stream()
                .sorted(Comparator.comparing(Calificacion::getAlumnoId))
                .map(this::toGradeDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void upsertGrades(Long assessmentId, GradesUpsertRequest request) {
        if (request.grades().size() > MAX_GRADES_PER_REQUEST) {
            throw new PortalDocenteException(ErrorCode.INVALID_REQUEST, 
                "Cantidad máxima de calificaciones por request: " + MAX_GRADES_PER_REQUEST);
        }
        
        Evaluacion evaluacion = requireEvaluacion(assessmentId);
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignmentWithRole(teacherId, evaluacion.getCursoId(), WRITE_ROLES);

        for (GradesUpsertRequest.GradeInputDto input : request.grades()) {
            String gradeValue = normalizeGrade(input.grade());
            Calificacion calificacion = calificacionRepository.findByAssessmentIdAndAlumnoId(assessmentId, input.studentId())
                    .orElseGet(() -> {
                        Calificacion nuevo = new Calificacion();
                        nuevo.setAssessmentId(assessmentId);
                        nuevo.setAlumnoId(input.studentId());
                        return nuevo;
                    });
            calificacion.setValor(gradeValue);
            calificacionRepository.save(calificacion);
        }
    }

    /**
     * Publica las calificaciones de una evaluación, marcando todas como publicadas.
     * Envía eventos individuales por cada calificación con valor no nulo.
     * Utiliza patrón de idempotencia para prevenir publicaciones duplicadas.
     * 
     * @param assessmentId ID de la evaluación a publicar
     * @param idempotencyKey Clave requerida para garantizar idempotencia
     * @return Respuesta con cantidad de calificaciones publicadas y timestamp
     * @throws PortalDocenteException si ya fueron publicadas, clave faltante o permisos insuficientes
     */
    @Transactional
    public GradesPublishResponse publishGrades(Long assessmentId, String idempotencyKey) {
        String correlationId = MDC.get("X-Correlation-Id");
        log.info("[START] publishGrades - assessmentId={}, idempotencyKey={}, correlationId={}",
                assessmentId, idempotencyKey, correlationId);
        
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new PortalDocenteException(ErrorCode.IDEMPOTENCY_KEY_REQUIRED);
        }
        Evaluacion evaluacion = requireEvaluacion(assessmentId);
        Long teacherId = teacherContext.requireTeacherId();
        AsignacionDocente asignacion = courseAccessService.requireAssignmentWithRole(teacherId, evaluacion.getCursoId(), WRITE_ROLES);
        Curso curso = asignacion.getCurso();

        String ambito = IDEMPOTENCY_SCOPE_PREFIX + assessmentId;
        RegistroIdempotencia existing = idempotenciaRepository.findByAmbitoAndClave(ambito, idempotencyKey).orElse(null);
        if (existing != null) {
            return new GradesPublishResponse(assessmentId, 0, null);
        }

        List<Calificacion> calificaciones = calificacionRepository.findByAssessmentId(assessmentId);
        boolean alreadyPublished = calificaciones.stream().anyMatch(Calificacion::isPublicado);
        if (alreadyPublished) {
            throw new PortalDocenteException(ErrorCode.PUBLISH_ALREADY_DONE);
        }

        OffsetDateTime publishedAt = OffsetDateTime.now(ZoneId.of(portalProperties.getTimeZone()));
        int publishedCount = 0;
        for (Calificacion calificacion : calificaciones) {
            calificacion.setPublicado(true);
            calificacion.setPublicadoPor(teacherId);
            calificacion.setPublicadoEn(publishedAt.toLocalDateTime());
            calificacionRepository.save(calificacion);
            if (calificacion.getValor() != null) {
                publishGradeEvent(curso, evaluacion, calificacion, teacherId, publishedAt);
                publishedCount++;
            }
        }

        RegistroIdempotencia registro = new RegistroIdempotencia();
        registro.setAmbito(ambito);
        registro.setClave(idempotencyKey);
        registro.setHttpStatus(200);
        registro.setRespuestaHash(hashResponse(assessmentId, publishedCount));
        registro.setCreadoEn(java.time.LocalDateTime.now());
        idempotenciaRepository.save(registro);

        log.info("[END] publishGrades - assessmentId={}, publishedCount={}, correlationId={}",
                assessmentId, publishedCount, correlationId);
        
        return new GradesPublishResponse(assessmentId, publishedCount, publishedAt);
    }

    private void publishGradeEvent(Curso curso,
                                   Evaluacion evaluacion,
                                   Calificacion calificacion,
                                   Long teacherId,
                                   OffsetDateTime publishedAt) {
        GradePublishedEvent payload = new GradePublishedEvent(
                UUID.randomUUID().toString(),
                publishedAt,
                curso.getCursoId(),
                curso.getPeriodo(),
                evaluacion.getAssessmentId(),
                evaluacion.getTipo(),
                calificacion.getAlumnoId(),
                calificacion.getValor(),
                teacherId
        );
        String correlationId = MDC.get("X-Correlation-Id");
        EventEnvelope<GradePublishedEvent> envelope = EventEnvelope.of(
                "exam.grade.published",
                "teachers-portal",
                "1.0",
                payload,
                correlationId,
                Map.of("courseId", curso.getCursoId(), "assessmentId", evaluacion.getAssessmentId())
        );
        eventPublisher.publish(envelope);
    }

    private String normalizeGrade(String grade) {
        if (grade == null || grade.isBlank()) {
            return null;
        }
        String trimmed = grade.trim().toUpperCase(Locale.ROOT);
        if ("AUSENTE".equals(trimmed)) {
            return "AUSENTE";
        }
        try {
            int value = Integer.parseInt(trimmed);
            if (value < MIN_GRADE || value > MAX_GRADE) {
                throw new PortalDocenteException(ErrorCode.GRADE_INVALID_VALUE, 
                    "Nota debe estar entre " + MIN_GRADE + " y " + MAX_GRADE);
            }
            return String.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new PortalDocenteException(ErrorCode.GRADE_INVALID_VALUE);
        }
    }

    @Transactional(readOnly = true)
    public List<CalificacionCursoDto> getCourseGrades(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignment(teacherId, courseId);

        // Traer todas las evaluaciones del curso
        List<Evaluacion> evaluaciones = evaluacionRepository.findByCursoId(courseId);
        if (evaluaciones.isEmpty()) {
            throw new PortalDocenteException(ErrorCode.RESOURCE_NOT_FOUND, "No hay evaluaciones para este curso");
        }

        // Traer todas las calificaciones de esas evaluaciones
        List<Long> assessmentIds = evaluaciones.stream()
                .map(Evaluacion::getAssessmentId)
                .collect(Collectors.toList());
        List<Calificacion> calificaciones = calificacionRepository.findByAssessmentIdIn(assessmentIds);

        // Agrupar por evaluación
        Map<Long, List<Calificacion>> calificacionesPorEval = calificaciones.stream()
                .collect(Collectors.groupingBy(Calificacion::getAssessmentId));

        // Armar DTO
        return evaluaciones.stream()
                .sorted(Comparator.comparing(Evaluacion::getFecha))
                .map(eval -> new CalificacionCursoDto(
                        eval.getAssessmentId(),
                        eval.getTipo(),
                        eval.getFecha(),
                        calificacionesPorEval.getOrDefault(eval.getAssessmentId(), List.of())
                                .stream()
                                .map(this::toGradeDto)
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    //Crear desde front una nueva assessment
    @Transactional
    public AssessmentDto createAssessment(Long courseId, CreateAssessmentRequest request) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignmentWithRole(teacherId, courseId, WRITE_ROLES);

        Evaluacion eval = new Evaluacion();
        eval.setCursoId(courseId);
        eval.setTipo(request.tipo());
        eval.setFecha(request.fecha());
        evaluacionRepository.save(eval);

        return new AssessmentDto(eval.getAssessmentId(), courseId, eval.getTipo(), eval.getFecha());
    }

    private Evaluacion requireEvaluacion(Long assessmentId) {
        return evaluacionRepository.findById(assessmentId)
                .orElseThrow(() -> new PortalDocenteException(ErrorCode.RESOURCE_NOT_FOUND, 
                    "Evaluación no encontrada"));
    }
    
    private GradeDto toGradeDto(Calificacion calificacion) {
        return new GradeDto(calificacion.getAlumnoId(), calificacion.getValor(), calificacion.isPublicado());
    }

    private String hashResponse(Long assessmentId, int publishedCount) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((assessmentId + ":" + publishedCount).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo calcular hash", e);
        }
    }

    private record GradePublishedEvent(String eventId,
                                       OffsetDateTime occurredAt,
                                       Long courseId,
                                       String term,
                                       Long assessmentId,
                                       TipoEvaluacion assessmentType,
                                       Long studentId,
                                       String grade,
                                       Long publishedBy) {
    }
}
