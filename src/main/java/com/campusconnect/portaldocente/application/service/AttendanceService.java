package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AttendanceItemDto;
import com.campusconnect.portaldocente.application.dto.AttendanceItemRequest;
import com.campusconnect.portaldocente.application.dto.AttendanceRecordDto;
import com.campusconnect.portaldocente.application.dto.AttendanceSummaryDto;
import com.campusconnect.portaldocente.application.dto.AttendanceUpsertRequest;
import com.campusconnect.portaldocente.application.event.BatchEventPublisher;
import com.campusconnect.portaldocente.application.ports.outbound.OutboxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.*;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.FechaClaseCalendarioRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.InscripcionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.ItemAsistenciaRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroAsistenciaRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroIdempotenciaRepository;
import com.campusconnect.portaldocente.domain.model.RegistroIdempotencia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    private static final Set<RolDocente> ATTENDANCE_ROLES = EnumSet.of(RolDocente.TITULAR, RolDocente.AYUDANTE);
    private static final int MAX_ATTENDANCE_ITEMS_PER_REQUEST = 500;
    private static final String IDEMPOTENCY_SCOPE_PREFIX = "ATTENDANCE_UPSERT:";
    
    private static final Map<String, DayOfWeek> DIAS_SEMANA = Map.of(
            "LUNES", DayOfWeek.MONDAY,
            "MARTES", DayOfWeek.TUESDAY,
            "MIERCOLES", DayOfWeek.WEDNESDAY,
            "JUEVES", DayOfWeek.THURSDAY,
            "VIERNES", DayOfWeek.FRIDAY,
            "SABADO", DayOfWeek.SATURDAY,
            "DOMINGO", DayOfWeek.SUNDAY
    );

    private final TeacherContext teacherContext;
    private final CourseAccessService courseAccessService;
    private final RegistroAsistenciaRepository registroRepository;
    private final ItemAsistenciaRepository itemRepository;
    private final InscripcionRepository inscripcionRepository;
    private final FechaClaseCalendarioRepository fechaCalendarioRepository;
    private final OutboxService outboxService;
    private final BatchEventPublisher batchEventPublisher;
    private final PortalDocenteProperties portalProperties;
    private final RegistroIdempotenciaRepository idempotenciaRepository;
    private final ObjectMapper objectMapper;

    public AttendanceService(TeacherContext teacherContext,
                             CourseAccessService courseAccessService,
                             RegistroAsistenciaRepository registroRepository,
                             ItemAsistenciaRepository itemRepository,
                             InscripcionRepository inscripcionRepository,
                             FechaClaseCalendarioRepository fechaCalendarioRepository,
                             OutboxService outboxService,
                             BatchEventPublisher batchEventPublisher,
                             PortalDocenteProperties portalProperties,
                             RegistroIdempotenciaRepository idempotenciaRepository,
                             ObjectMapper objectMapper) {
        this.teacherContext = teacherContext;
        this.courseAccessService = courseAccessService;
        this.registroRepository = registroRepository;
        this.itemRepository = itemRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.fechaCalendarioRepository = fechaCalendarioRepository;
        this.outboxService = outboxService;
        this.batchEventPublisher = batchEventPublisher;
        this.portalProperties = portalProperties;
        this.idempotenciaRepository = idempotenciaRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Obtiene el registro de asistencia de un curso para una fecha específica.
     * 
     * @param courseId ID del curso
     * @param date Fecha del registro de asistencia
     * @return Registro con items de asistencia por alumno
     * @throws PortalDocenteException si el docente no tiene permisos o la fecha es inválida
     */
    @Transactional(readOnly = true)
    public AttendanceRecordDto getAttendance(Long courseId, LocalDate date) {
        Long teacherId = teacherContext.requireTeacherId();
        AsignacionDocente asignacion = courseAccessService.requireAssignmentWithRole(teacherId, courseId, ATTENDANCE_ROLES);
        Curso curso = asignacion.getCurso();
        RegistroAsistencia registro = registroRepository.findByCursoIdAndFecha(courseId, date).orElse(null);
        if (registro == null) {
            validateDate(curso, date);
        }
        Map<Long, ItemAsistencia> itemsByStudent = registro == null ? Map.of()
                : itemRepository.findByRegistroAsistenciaId(registro.getId()).stream()
                .collect(Collectors.toMap(ItemAsistencia::getAlumnoId, it -> it));
        List<AttendanceItemDto> items = buildAttendanceItems(courseId, itemsByStudent);
        return new AttendanceRecordDto(courseId, date, items);
    }

    /**
     * Crea o actualiza el registro de asistencia para un curso y fecha.
     * Publica eventos individuales por cada alumno.
     * Soporta idempotencia mediante header Idempotency-Key opcional.
     * 
     * @param courseId ID del curso
     * @param date Fecha del registro
     * @param request Lista de items de asistencia a guardar
     * @param idempotencyKey Clave opcional para garantizar idempotencia
     * @return Registro actualizado
     * @throws PortalDocenteException si el docente no tiene permisos, fecha inválida o datos incorrectos
     */
    @Transactional
    public AttendanceRecordDto upsertAttendance(Long courseId, LocalDate date, AttendanceUpsertRequest request, String idempotencyKey) {
        String correlationId = MDC.get("X-Correlation-Id");
        log.info("[START] upsertAttendance - courseId={}, date={}, itemCount={}, idempotencyKey={}, correlationId={}",
                courseId, date, request.items().size(), idempotencyKey, correlationId);
        
        Long teacherId = teacherContext.requireTeacherId();
        
        if (request.items().size() > MAX_ATTENDANCE_ITEMS_PER_REQUEST) {
            throw new PortalDocenteException(ErrorCode.INVALID_REQUEST,
                "Cantidad máxima de items por request: " + MAX_ATTENDANCE_ITEMS_PER_REQUEST);
        }
        
        // Verificar idempotencia si se provee clave
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            String ambito = IDEMPOTENCY_SCOPE_PREFIX + courseId + ":" + date;
            RegistroIdempotencia existing = idempotenciaRepository.findByAmbitoAndClave(ambito, idempotencyKey).orElse(null);
            if (existing != null) {
                log.info("[IDEMPOTENT] upsertAttendance - returning cached response for key={}", idempotencyKey);
                // Retornar respuesta actual (idempotente)
                return getAttendance(courseId, date);
            }
        }
        AsignacionDocente asignacion = courseAccessService.requireAssignmentWithRole(teacherId, courseId, ATTENDANCE_ROLES);
        Curso curso = asignacion.getCurso();

        validateDate(curso, date);

        RegistroAsistencia registro = registroRepository.findByCursoIdAndFecha(courseId, date)
                .orElseGet(() -> createRegistro(courseId, date, teacherId));
        registro.setActualizadoPor(teacherId);
        registro.setActualizadoEn(java.time.LocalDateTime.now());

        Map<Long, ItemAsistencia> existingItems = itemRepository.findByRegistroAsistenciaId(registro.getId()).stream()
                .collect(Collectors.toMap(ItemAsistencia::getAlumnoId, it -> it));

        Set<Long> validStudentIds = inscripcionRepository.findByCursoId(courseId).stream()
                .map(Inscripcion::getInscriptoId)
                .collect(Collectors.toSet());

        for (AttendanceItemRequest itemRequest : request.items()) {
            Long studentId = itemRequest.studentId();
            if (!validStudentIds.contains(studentId)) {
                throw new PortalDocenteException(ErrorCode.INVALID_REQUEST, "Alumno " + studentId + " no pertenece al curso");
            }
            ItemAsistencia entity = existingItems.getOrDefault(studentId, new ItemAsistencia());
            entity.setRegistroAsistenciaId(registro.getId());
            entity.setAlumnoId(studentId);
            entity.setEstado(EstadoAsistencia.valueOf(itemRequest.status()));
            entity.setActualizadoPor(teacherId);
            entity.setActualizadoEn(java.time.LocalDateTime.now());
            itemRepository.save(entity);
        }
        
        // Publicar eventos de asistencia en lote
        List<AttendanceItemRequest> itemsToPublish = request.items().stream()
                .filter(item -> item.status() != null)
                .toList();
        
        batchEventPublisher.publishBatchEvent(
            itemsToPublish,
            "attendance.updated",
            item -> Map.of(
                "courseId", courseId,
                "studentId", item.studentId(),
                "status", item.status(),
                "date", date.toString(),
                "teacherId", teacherId,
                "correlationId", correlationId,
                "timestamp", OffsetDateTime.now().toString()
            )
        );
        
        log.debug("Publicados {} eventos de asistencia en lote para curso {} y fecha {}", 
            request.items().size(), courseId, date);
            
        // Obtener el estado actualizado de los items
        Map<Long, ItemAsistencia> itemsByStudent = itemRepository
            .findByRegistroAsistenciaId(registro.getId())
            .stream()
            .collect(Collectors.toMap(ItemAsistencia::getAlumnoId, it -> it));
            
        List<AttendanceItemDto> items = buildAttendanceItems(courseId, itemsByStudent);
        
        // Guardar registro de idempotencia si se proveyó clave
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            String ambito = IDEMPOTENCY_SCOPE_PREFIX + courseId + ":" + date;
            RegistroIdempotencia registroIdem = new RegistroIdempotencia();
            registroIdem.setAmbito(ambito);
            registroIdem.setClave(idempotencyKey);
            registroIdem.setHttpStatus(200);
            registroIdem.setRespuestaHash(String.valueOf(items.size())); // Simple hash
            registroIdem.setCreadoEn(java.time.LocalDateTime.now());
            idempotenciaRepository.save(registroIdem);
        }
        
        log.info("[END] upsertAttendance - courseId={}, date={}, updatedCount={}, correlationId={}",
                courseId, date, request.items().size(), correlationId);
        
        return new AttendanceRecordDto(courseId, date, items);
    }

    @Transactional(readOnly = true)
    public List<AttendanceSummaryDto> getAttendanceSummary(Long courseId, LocalDate from, LocalDate to) {
        Long teacherId = teacherContext.requireTeacherId();
        courseAccessService.requireAssignmentWithRole(teacherId, courseId, ATTENDANCE_ROLES);
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(1);
        LocalDate end = to != null ? to : LocalDate.now();
        return registroRepository.findByCursoIdAndFechaBetween(courseId, start, end).stream()
                .map(registro -> {
                    List<ItemAsistencia> items = itemRepository.findByRegistroAsistenciaId(registro.getId());
                    return countAttendanceByStatus(registro.getFecha(), items);
                })
                .sorted(Comparator.comparing(AttendanceSummaryDto::date))
                .collect(Collectors.toList());
    }

    private AttendanceSummaryDto countAttendanceByStatus(LocalDate fecha, List<ItemAsistencia> items) {
        long presentes = 0;
        long ausentes = 0;
        long medias = 0;
        
        for (ItemAsistencia item : items) {
            switch (item.getEstado()) {
                case PRESENTE -> presentes++;
                case AUSENTE -> ausentes++;
                case MEDIA_FALTA -> medias++;
            }
        }
        
        return new AttendanceSummaryDto(fecha, presentes, ausentes, medias);
    }
    
    private RegistroAsistencia createRegistro(Long courseId, LocalDate date, Long teacherId) {
        LocalDateTime now = LocalDateTime.now();
        RegistroAsistencia registro = new RegistroAsistencia();
        registro.setCursoId(courseId);
        registro.setFecha(date);
        registro.setCreadoPor(teacherId);
        registro.setCreadoEn(now);
        registro.setActualizadoPor(teacherId);
        registro.setActualizadoEn(now);
        return registroRepository.save(registro);
    }

    private void validateDate(Curso curso, LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new PortalDocenteException(ErrorCode.ATTENDANCE_TOO_EARLY);
        }
        DayOfWeek expected = parseDiaSemana(curso.getDiaSemana());
        if (expected != null && expected != date.getDayOfWeek()) {
            throw new PortalDocenteException(ErrorCode.ATTENDANCE_DAY_MISMATCH, "Se esperaba " + expected + " pero se recibio " + date.getDayOfWeek());
        }
        if (fechaCalendarioRepository.existsByCursoId(curso.getCursoId())
                && !fechaCalendarioRepository.existsByCursoIdAndFecha(curso.getCursoId(), date)) {
            throw new PortalDocenteException(ErrorCode.ATTENDANCE_DAY_MISMATCH, "La fecha no figura en el calendario oficial");
        }
    }

    private DayOfWeek parseDiaSemana(String diaSemana) {
        if (diaSemana == null) {
            return null;
        }
        String normalized = Normalizer.normalize(diaSemana.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toUpperCase(Locale.ROOT);
        return DIAS_SEMANA.get(normalized);
    }

    private EstadoAsistencia parseEstado(String status) {
        if (status == null) {
            throw new PortalDocenteException(ErrorCode.ATTENDANCE_INVALID_STATE, "Estado requerido");
        }
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "P", "PRESENTE" -> EstadoAsistencia.PRESENTE;
            case "A", "AUSENTE" -> EstadoAsistencia.AUSENTE;
            case "M", "MEDIA_FALTA", "MEDIA" -> EstadoAsistencia.MEDIA_FALTA;
            default -> throw new PortalDocenteException(ErrorCode.ATTENDANCE_INVALID_STATE, "Estado desconocido: " + status);
        };
    }

    private List<AttendanceItemDto> buildAttendanceItems(Long courseId, Map<Long, ItemAsistencia> itemsByStudent) {
        return inscripcionRepository.findByCursoId(courseId).stream()
                .map(inscripcion -> {
                    ItemAsistencia item = itemsByStudent.get(inscripcion.getInscriptoId());
                    String status = item != null ? item.getEstado().getCodigo() : null;
                    return new AttendanceItemDto(inscripcion.getInscriptoId(), inscripcion.getNombre(), status);
                })
                .sorted(Comparator.comparing(AttendanceItemDto::studentName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .collect(Collectors.toList());
    }

    private void publishAttendanceEvent(Curso curso, Long studentId, EstadoAsistencia estado, Long publishedBy) {
        AttendanceEventPayload payload = new AttendanceEventPayload(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(ZoneId.of(portalProperties.getTimeZone())),
                curso.getCursoId(),
                curso.getPeriodo(),
                studentId,
                estado.getCodigo(),
                publishedBy
        );
        String correlationId = MDC.get("X-Correlation-Id");
        Map<String, Object> attributes = Map.of("courseId", curso.getCursoId(), "studentId", studentId);
        
        // Publicar evento usando el patrón Outbox
        outboxService.saveForPublishing(
                "course.attendance.published",
                payload,
                correlationId,
                attributes
        );
    }

    private record AttendanceEventPayload(String eventId,
                                           OffsetDateTime occurredAt,
                                           Long courseId,
                                           String term,
                                           Long studentId,
                                           String attendanceStatus,
                                           Long publishedBy) {
    }
}






