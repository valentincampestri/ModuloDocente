package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.GradesUpsertRequest;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.Curso;
import com.campusconnect.portaldocente.domain.model.Evaluacion;
import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.Turno;
import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.CalificacionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.EvaluacionRepository;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.RegistroIdempotenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GradeServiceTest {

    @Mock
    private TeacherContext teacherContext;
    @Mock
    private CourseAccessService courseAccessService;
    @Mock
    private EvaluacionRepository evaluacionRepository;
    @Mock
    private CalificacionRepository calificacionRepository;
    @Mock
    private RegistroIdempotenciaRepository idempotenciaRepository;
    @Mock
    private DomainEventPublisher eventPublisher;

    private GradeService gradeService;

    @BeforeEach
    void setUp() {
        PortalDocenteProperties properties = new PortalDocenteProperties();
        properties.setTimeZone("America/Argentina/Buenos_Aires");
        gradeService = new GradeService(teacherContext, courseAccessService, evaluacionRepository,
                calificacionRepository, idempotenciaRepository, eventPublisher, properties);
    }

    @Test
    @DisplayName("Debe rechazar valores de nota invalidos")
    void upsertGradesInvalidValue() {
        when(teacherContext.requireTeacherId()).thenReturn(1000L);
        Evaluacion evaluacion = buildEvaluacion();
        when(evaluacionRepository.findById(10L)).thenReturn(Optional.of(evaluacion));
        AsignacionDocente asignacion = Mockito.mock(AsignacionDocente.class);
        when(asignacion.getCurso()).thenReturn(buildCurso());
        lenient().when(courseAccessService.requireAssignmentWithRole(eq(1000L), eq(2000L), any(Set.class))).thenReturn(asignacion);

        GradesUpsertRequest request = new GradesUpsertRequest(2000L,
                List.of(new GradesUpsertRequest.GradeInputDto(300L, "-1")));

        PortalDocenteException ex = assertThrows(PortalDocenteException.class,
                () -> gradeService.upsertGrades(10L, request));
        assertEquals(ErrorCode.GRADE_INVALID_VALUE, ex.getErrorCode());
    }

    private Evaluacion buildEvaluacion() {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setAssessmentId(10L);
        evaluacion.setCursoId(2000L);
        evaluacion.setTipo(com.campusconnect.portaldocente.domain.model.TipoEvaluacion.PARCIAL_1);
        evaluacion.setFecha(LocalDate.now());
        return evaluacion;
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
}







