package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.AttendanceItemRequest;
import com.campusconnect.portaldocente.application.dto.AttendanceUpsertRequest;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.Curso;
import com.campusconnect.portaldocente.domain.model.EstadoInscripcion;
import com.campusconnect.portaldocente.domain.model.Inscripcion;
import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.RegistroAsistencia;
import com.campusconnect.portaldocente.domain.model.Turno;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.FechaClaseCalendarioRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.InscripcionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.ItemAsistenciaRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroAsistenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private TeacherContext teacherContext;
    @Mock
    private CourseAccessService courseAccessService;
    @Mock
    private RegistroAsistenciaRepository registroRepository;
    @Mock
    private ItemAsistenciaRepository itemRepository;
    @Mock
    private InscripcionRepository inscripcionRepository;
    @Mock
    private FechaClaseCalendarioRepository calendarioRepository;
    @Mock
    private com.campusconnect.portaldocente.application.ports.outbound.OutboxService outboxService;
    @Mock
    private com.campusconnect.portaldocente.application.event.BatchEventPublisher batchEventPublisher;
    @Mock
    private com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroIdempotenciaRepository idempotenciaRepository;
    @Mock
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        PortalDocenteProperties properties = new PortalDocenteProperties();
        properties.setTimeZone("America/Argentina/Buenos_Aires");
        attendanceService = new AttendanceService(
                teacherContext, 
                courseAccessService, 
                registroRepository,
                itemRepository, 
                inscripcionRepository, 
                calendarioRepository, 
                outboxService,
                batchEventPublisher,
                properties,
                idempotenciaRepository,
                objectMapper
        );
    }

    @Test
    @DisplayName("Debe rechazar estados de asistencia invalidos")
    void upsertAttendanceInvalidState() {
        when(teacherContext.requireTeacherId()).thenReturn(1000L);
        Curso curso = buildCurso();
        AsignacionDocente asignacion = Mockito.mock(AsignacionDocente.class);
        when(asignacion.getCurso()).thenReturn(curso);
        when(courseAccessService.requireAssignmentWithRole(eq(1000L), eq(2000L), any(Set.class))).thenReturn(asignacion);
        when(inscripcionRepository.findByCursoId(2000L)).thenReturn(List.of(buildInscripcion(300L, "Juan")));
        when(registroRepository.findByCursoIdAndFecha(eq(2000L), any(LocalDate.class))).thenReturn(Optional.empty());
        when(registroRepository.save(any(RegistroAsistencia.class))).thenAnswer(invocation -> {
            RegistroAsistencia reg = invocation.getArgument(0);
            reg.setId(1L);
            return reg;
        });
        when(itemRepository.findByRegistroAsistenciaId(anyLong())).thenReturn(List.of());
        when(calendarioRepository.existsByCursoId(2000L)).thenReturn(false);

        AttendanceUpsertRequest request = new AttendanceUpsertRequest(List.of(new AttendanceItemRequest(300L, "INVALID")));

        LocalDate computed = LocalDate.now().with(DayOfWeek.MONDAY);
        if (computed.isAfter(LocalDate.now())) {
            computed = computed.minusWeeks(1);
        }
        final LocalDate classDate = computed;
        PortalDocenteException ex = assertThrows(PortalDocenteException.class,
                () -> attendanceService.upsertAttendance(2000L, classDate, request, null));
        assertEquals(ErrorCode.ATTENDANCE_INVALID_STATE, ex.getErrorCode());
    }

    private Curso buildCurso() {
        Curso curso = new Curso();
        curso.setCursoId(2000L);
        curso.setMateriaId(500L);
        curso.setMateria("Programacion");
        curso.setComision("A");
        curso.setModalidad(Modalidad.PRESENCIAL);
        curso.setCampus("Campus Central");
        curso.setAula("101");
        curso.setPeriodo("2025Q1");
        curso.setDiaSemana("LUNES");
        curso.setTurno(Turno.MANIANA);
        curso.setPromocionable(true);
        return curso;
    }

    private Inscripcion buildInscripcion(Long alumnoId, String nombre) {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setCursoId(2000L);
        inscripcion.setInscriptoId(alumnoId);
        inscripcion.setNombre(nombre);
        inscripcion.setEstado(EstadoInscripcion.REGULAR);
        return inscripcion;
    }
}


