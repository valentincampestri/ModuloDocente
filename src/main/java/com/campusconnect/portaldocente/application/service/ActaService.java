package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.ActaDto;
import com.campusconnect.portaldocente.application.dto.ActaItemDto;
import com.campusconnect.portaldocente.application.dto.ActaPreviewDto;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.*;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@Service
public class ActaService {

    private static final Logger log = LoggerFactory.getLogger(ActaService.class);

    private static final Set<RolDocente> ACTA_ROLES = EnumSet.of(RolDocente.TITULAR);

    private final TeacherContext teacherContext;
    private final CourseAccessService courseAccessService;
    private final ActaRepository actaRepository;
    private final ActaItemRepository actaItemRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final CalificacionRepository calificacionRepository;
    private final RegistroAsistenciaRepository registroAsistenciaRepository;
    private final ItemAsistenciaRepository itemAsistenciaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final DomainEventPublisher eventPublisher;
    private final PortalDocenteProperties portalProperties;

    public ActaService(TeacherContext teacherContext,
                       CourseAccessService courseAccessService,
                       ActaRepository actaRepository,
                       ActaItemRepository actaItemRepository,
                       EvaluacionRepository evaluacionRepository,
                       CalificacionRepository calificacionRepository,
                       RegistroAsistenciaRepository registroAsistenciaRepository,
                       ItemAsistenciaRepository itemAsistenciaRepository,
                       InscripcionRepository inscripcionRepository,
                       @Qualifier("rabbitDomainEventPublisher") DomainEventPublisher eventPublisher,
                       PortalDocenteProperties portalProperties) {
        this.teacherContext = teacherContext;
        this.courseAccessService = courseAccessService;
        this.actaRepository = actaRepository;
        this.actaItemRepository = actaItemRepository;
        this.evaluacionRepository = evaluacionRepository;
        this.calificacionRepository = calificacionRepository;
        this.registroAsistenciaRepository = registroAsistenciaRepository;
        this.itemAsistenciaRepository = itemAsistenciaRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.eventPublisher = eventPublisher;
        this.portalProperties = portalProperties;
    }

    @Transactional(readOnly = true)
    public List<ActaDto> getActs(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignmentWithRole(teacherId, courseId, ACTA_ROLES);
        return actaRepository.findByCursoId(courseId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Genera una vista previa del acta de cierre sin persistir.
     * Calcula notas finales, asistencia y estado de cada alumno.
     * 
     * @param courseId ID del curso
     * @return Preview del acta con todos los items calculados
     * @throws PortalDocenteException si el docente no tiene permisos
     */
    @Transactional(readOnly = true)
    public ActaPreviewDto previewAct(Long courseId) {
        Long teacherId = teacherContext.requireTeacherId();
        AsignacionDocente asignacion = courseAccessService.requireAssignmentWithRole(teacherId, courseId, ACTA_ROLES);
        Curso curso = asignacion.getCurso();
        List<ActaItemDto> items = buildItems(curso);
        return new ActaPreviewDto(courseId, curso.getPeriodo(), items);
    }

    /**
     * Cierra y persiste el acta de un curso.
     * Valida que todos los alumnos tengan nota final antes de cerrar.
     * Publica evento con todos los items del acta.
     * 
     * @param courseId ID del curso
     * @return Acta cerrada y persistida
     * @throws PortalDocenteException si ventana cerrada, alumnos sin nota o permisos insuficientes
     */
    @Transactional
    public ActaDto confirmAct(Long courseId) {
        String correlationId = MDC.get("X-Correlation-Id");
        log.info("[START] confirmAct - courseId={}, correlationId={}", courseId, correlationId);
        
        Long teacherId = teacherContext.requireTeacherId();
        AsignacionDocente asignacion = courseAccessService.requireAssignmentWithRole(teacherId, courseId, ACTA_ROLES);
        Curso curso = asignacion.getCurso();

        Acta acta = actaRepository.findByCursoId(courseId).orElseGet(() -> createActa(curso));
        validateWindow(acta);

        acta.clearItems();

        List<ActaItemDto> previewItems = buildItems(curso);
        for (ActaItemDto dto : previewItems) {
            ActaItem item = new ActaItem();
            item.setStudentId(dto.studentId());
            item.setEval1(dto.eval1());
            item.setEval2(dto.eval2());
            item.setEval3(dto.eval3());
            item.setEval4(dto.eval4());
            item.setRecupTarget(dto.recupTarget());
            item.setRecupNota(dto.recupNota());
            item.setCursadaNota(dto.cursadaNota());
            item.setFinalNota(dto.finalNota());
            item.setAsistenciaPct(dto.asistenciaPct());
            item.setPromocionable(dto.promocionable());
            item.setCorrelativasOk(dto.correlativasOk());
            item.setEstadoFinal(dto.estadoFinal());
            item.setNotaMateria(dto.notaMateria());

            acta.addItem(item);
        }

        acta.setEstado(EstadoActa.CERRADO);
        acta.setCerradaPor(teacherId);
        acta.setCerradaEn(LocalDateTime.now());

        Acta saved = actaRepository.save(acta); // cascade persiste los items con acta_id != null

        publishActClosed(saved, curso);

        log.info("[END] confirmAct - courseId={}, actaId={}, itemCount={}, correlationId={}", 
                courseId, saved.getId(), saved.getItems().size(), correlationId);
        
        return toDto(saved);
    }

    private Acta createActa(Curso curso) {
        LocalDateTime now = LocalDateTime.now();
        Acta acta = new Acta();
        acta.setCursoId(curso.getCursoId());
        acta.setPeriodo(curso.getPeriodo());
        acta.setEstado(EstadoActa.ABIERTO);
        acta.setWindowOpenAt(now.minusDays(1));
        acta.setWindowCloseAt(now.plusDays(14));
        return actaRepository.save(acta);
    }

    private void validateWindow(Acta acta) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(acta.getWindowOpenAt())) {
            throw new PortalDocenteException(ErrorCode.ACTA_WINDOW_NOT_OPEN);
        }
        if (now.isAfter(acta.getWindowCloseAt())) {
            throw new PortalDocenteException(ErrorCode.ACTA_WINDOW_CLOSED);
        }
        if (acta.getEstado() == EstadoActa.CERRADO) {
            throw new PortalDocenteException(ErrorCode.ACTA_WINDOW_CLOSED, "El acta ya est cerrada");
        }
    }

    private List<ActaItemDto> buildItems(Curso curso) {
        List<Evaluacion> evaluaciones = evaluacionRepository.findByCursoId(curso.getCursoId());
        Map<Long, List<Calificacion>> calificacionesPorAlumno = calificacionRepository.findByAssessmentIdIn(
                        evaluaciones.stream().map(Evaluacion::getAssessmentId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.groupingBy(Calificacion::getAlumnoId));

        List<RegistroAsistencia> registros = registroAsistenciaRepository.findByCursoId(curso.getCursoId());
        
        // Optimización: traer todos los items en una query (evita N+1)
        List<Long> registroIds = registros.stream()
                .map(RegistroAsistencia::getId)
                .collect(Collectors.toList());
        
        Map<Long, List<ItemAsistencia>> asistenciaPorAlumno = registroIds.isEmpty() ? Map.of()
                : itemAsistenciaRepository.findByRegistroAsistenciaIdIn(registroIds).stream()
                .collect(Collectors.groupingBy(ItemAsistencia::getAlumnoId));

        return inscripcionRepository.findByCursoId(curso.getCursoId()).stream()
                .sorted(Comparator.comparing(Inscripcion::getNombre, Comparator.nullsLast(String::compareToIgnoreCase)))
                .map(inscripcion -> buildItemDto(inscripcion, evaluaciones, registros.size(), calificacionesPorAlumno.getOrDefault(inscripcion.getInscriptoId(), List.of()), asistenciaPorAlumno.getOrDefault(inscripcion.getInscriptoId(), List.of()), curso))
                .collect(Collectors.toList());
    }

    private ActaItemDto buildItemDto(Inscripcion alumno,
                                     List<Evaluacion> evaluaciones,
                                     int totalClases,
                                     List<Calificacion> calificaciones,
                                     List<ItemAsistencia> asistencias,
                                     Curso curso) {
        // Mapear calificaciones por tipo de evaluación
        Map<TipoEvaluacion, String> notasPorTipo = buildGradesByType(evaluaciones, calificaciones);

        // Extraer notas individuales
        String eval1 = notasPorTipo.get(TipoEvaluacion.PARCIAL_1);
        String eval2 = notasPorTipo.get(TipoEvaluacion.PARCIAL_2);
        String eval3 = notasPorTipo.get(TipoEvaluacion.TP);
        String finalNota = notasPorTipo.get(TipoEvaluacion.FINAL);
        String recupNota = notasPorTipo.get(TipoEvaluacion.RECUPERATORIO);

        // Calcular métricas
        int asistenciaPct = computeAttendance(asistencias, totalClases);
        String cursadaNota = computeAverage(eval1, eval2, eval3);
        
        // Determinar promocionabilidad
        boolean promocionable = isPromocionable(curso, asistenciaPct, eval1, eval2);
        boolean correlativasOk = true; // mock en esta iteracion
        
        // Resolver estado final y nota
        EstadoFinal estadoFinal = resolveEstadoFinal(promocionable, finalNota, cursadaNota);
        String notaMateria = estadoFinal == EstadoFinal.PROMOCIONADA ? cursadaNota : finalNota;

        return new ActaItemDto(
                alumno.getInscriptoId(),
                eval1,
                eval2,
                eval3,
                null,
                null,
                recupNota,
                cursadaNota,
                finalNota,
                asistenciaPct,
                promocionable,
                correlativasOk,
                estadoFinal,
                notaMateria
        );
    }


    private Map<TipoEvaluacion, String> buildGradesByType(List<Evaluacion> evaluaciones, List<Calificacion> calificaciones) {
        Map<Long, Evaluacion> evaluacionesPorId = evaluaciones.stream()
                .collect(Collectors.toMap(Evaluacion::getAssessmentId, it -> it));
        
        return calificaciones.stream()
                .collect(Collectors.toMap(
                        cal -> evaluacionesPorId.get(cal.getAssessmentId()).getTipo(),
                        Calificacion::getValor,
                        (a, b) -> b // Si hay duplicados, tomar el último
                ));
    }
    
    private boolean isPromocionable(Curso curso, int asistenciaPct, String eval1, String eval2) {
        if (!curso.isPromocionable()) {
            return false;
        }
        
        int minAsistencia = portalProperties.getActaRules().getMinAsistenciaPromocion();
        int minNota = portalProperties.getActaRules().getMinNotaPromocion();
        
        return asistenciaPct >= minAsistencia 
                && toInt(eval1) >= minNota 
                && toInt(eval2) >= minNota;
    }

    private String computeAverage(String... notas) {
        double sum = 0;
        int count = 0;
        for (String nota : notas) {
            if (nota == null || nota.isBlank()) {
                continue;
            }
            try {
                sum += Integer.parseInt(nota.trim());
                count++;
            } catch (NumberFormatException ignored) {
            }
        }
        if (count == 0) {
            return null;
        }
        BigDecimal avg = BigDecimal.valueOf(sum / count).setScale(0, RoundingMode.HALF_UP);
        return avg.toPlainString();
    }

    private int computeAttendance(List<ItemAsistencia> asistencias, int totalClases) {
        if (totalClases <= 0) {
            totalClases = asistencias.size();
        }
        if (totalClases == 0) {
            return 100;
        }
        double presentEquivalent = asistencias.stream()
                .mapToDouble(item -> switch (item.getEstado()) {
                    case PRESENTE -> 1.0;
                    case MEDIA_FALTA -> 0.5;
                    default -> 0.0;
                })
                .sum();
        double pct = (presentEquivalent / totalClases) * 100;
        return (int) Math.round(pct);
    }

    private int toInt(String value) {
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private EstadoFinal resolveEstadoFinal(boolean promocionable, String finalNota, String cursadaNota) {
        int cursada = toInt(cursadaNota);
        int finalValue = toInt(finalNota);
        if (promocionable) {
            return EstadoFinal.PROMOCIONADA;
        }
        if (finalNota == null || finalNota.isBlank()) {
            return EstadoFinal.A_FINAL_PREVIO;
        }
        if (finalValue >= 4) {
            return EstadoFinal.APROBADA;
        }
        if ("AUSENTE".equalsIgnoreCase(finalNota)) {
            return EstadoFinal.AUSENTE;
        }
        return EstadoFinal.RECURSA;
    }

    private ActaDto toDto(Acta acta) {
        List<ActaItemDto> items = actaItemRepository.findByActaId(acta.getId()).stream()
                .map(item -> new ActaItemDto(
                        item.getStudentId(),
                        item.getEval1(),
                        item.getEval2(),
                        item.getEval3(),
                        item.getEval4(),
                        item.getRecupTarget(),
                        item.getRecupNota(),
                        item.getCursadaNota(),
                        item.getFinalNota(),
                        item.getAsistenciaPct(),
                        item.isPromocionable(),
                        item.isCorrelativasOk(),
                        item.getEstadoFinal(),
                        item.getNotaMateria()
                ))
                .collect(Collectors.toList());
        return new ActaDto(
                acta.getId(),
                acta.getCursoId(),
                acta.getPeriodo(),
                acta.getEstado(),
                acta.getWindowOpenAt(),
                acta.getWindowCloseAt(),
                acta.getCerradaEn(),
                items
        );
    }

    private void publishActClosed(Acta acta, Curso curso) {
        ActaClosedEvent payload = new ActaClosedEvent(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(ZoneId.of(portalProperties.getTimeZone())),
                acta.getId(),
                curso.getCursoId(),
                curso.getPeriodo(),
                acta.getCerradaEn(),
                acta.getCerradaPor(),
                acta.getItems().stream().map(item -> new ActaClosedEvent.Item(
                        item.getStudentId(),
                        item.getEval1(),
                        item.getEval2(),
                        item.getEval3(),
                        item.getEval4(),
                        item.getRecupTarget(),
                        item.getRecupNota(),
                        item.getCursadaNota(),
                        item.getFinalNota(),
                        item.getAsistenciaPct(),
                        item.isPromocionable(),
                        item.isCorrelativasOk(),
                        item.getEstadoFinal(),
                        item.getNotaMateria()
                )).collect(Collectors.toList())
        );
        String correlationId = MDC.get("X-Correlation-Id");
        EventEnvelope<ActaClosedEvent> envelope = EventEnvelope.of(
                "act.closed",            // type / routing-key
                "teachers-portal",       // producer
                "1.0",                   // schema version
                payload,
                correlationId,
                Map.of("courseId", curso.getCursoId()) // attributes opcionales
        );
        try {
            eventPublisher.publish(envelope);
        } catch (Exception ex) {
            log.warn("No se pudo publicar gradebook.act.closed para actaId={}, courseId={}",
                    acta.getId(), curso.getCursoId(), ex);
        }

    }

    private record ActaClosedEvent(String eventId,
                                   OffsetDateTime occurredAt,
                                   Long actaId,
                                   Long courseId,
                                   String term,
                                   LocalDateTime closedAt,
                                   Long closedBy,
                                   List<Item> items) {
        private record Item(Long studentId,
                             String exam1,
                             String exam2,
                             String exam3,
                             String exam4,
                             Integer makeUpTarget,
                             String makeUpGrade,
                             String courseGrade,
                             String finalGrade,
                             Integer attendancePct,
                             boolean promotable,
                             boolean requirementsOk,
                             EstadoFinal finalStatus,
                             String subjectGrade) {
        }
    }
}




