package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.domain.model.AsignacionDocente;
import com.campusconnect.portaldocente.domain.model.Curso;
import com.campusconnect.portaldocente.domain.model.EstadoInscripcion;
import com.campusconnect.portaldocente.domain.model.Inscripcion;
import com.campusconnect.portaldocente.domain.model.RolCurso;
import com.campusconnect.portaldocente.domain.model.RolDocente;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.InscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import static com.campusconnect.portaldocente.domain.model.RolDocente.AYUDANTE;

@Service
public class CourseAccessService {

    private final InscripcionRepository inscripcionRepository;

    public CourseAccessService(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
    }

    @Transactional(readOnly = true)
    public AsignacionDocente requireAssignmentWithRole(Long teacherId, Long courseId, Set<RolDocente> rolesPermitidos) {
        // Mapa de equivalencias: RolDocente -> (rol_curso en tabla inscripcion)
        // Aceptamos tanto AYUDANTE como AUXILIAR para el rol docente AYUDANTE.
        EnumMap<RolDocente, EnumSet<RolCurso>> mapa = new EnumMap<>(RolDocente.class);
        mapa.put(RolDocente.TITULAR, EnumSet.of(RolCurso.TITULAR));

        // Si tu enum RolCurso NO tiene AYUDANTE, dejá solo AUXILIAR.
        // Si lo tiene, aceptamos ambos sin riesgo de duplicados (EnumSet deduplica).
        EnumSet<RolCurso> ayudantes = EnumSet.noneOf(RolCurso.class);
        // Intenta agregar AYUDANTE si existe en tu enum
        try {
            ayudantes.add(RolCurso.AUXILIAR);
        } catch (IllegalArgumentException ignored) {
            // tu enum quizás no tenga AYUDANTE; no pasa nada
        }
        ayudantes.add(RolCurso.AUXILIAR);
        mapa.put(AYUDANTE, ayudantes);

        // Expandir roles permitidos a los equivalentes de rol_curso
        EnumSet<RolCurso> rolesCurso = EnumSet.noneOf(RolCurso.class);
        for (RolDocente rd : rolesPermitidos) {
            EnumSet<RolCurso> equiv = mapa.get(rd);
            if (equiv != null) rolesCurso.addAll(equiv);
        }
        if (rolesCurso.isEmpty()) {
            throw new PortalDocenteException(ErrorCode.COURSE_FORBIDDEN, "Rol no permitido para acceder al curso.");
        }

        // Buscar la inscripción ACTIVA del docente para ese curso con alguno de los roles aceptados
        Inscripcion insc = inscripcionRepository
                .findFirstByCursoIdAndInscriptoIdAndRolCursoInAndEstado(
                        courseId, teacherId, rolesCurso, EstadoInscripcion.ACTIVA)
                .orElseThrow(() -> new PortalDocenteException(
                        ErrorCode.COURSE_FORBIDDEN, "El docente no esta asignado al curso."));


        // Armar la asignación para los servicios consumidores
        AsignacionDocente asignacion = new AsignacionDocente();
        asignacion.setCurso(insc.getCurso() != null ? insc.getCurso() : buildCursoLigero(courseId));
        asignacion.setDocenteId(teacherId);
        asignacion.setRol(mapearRolCursoADeclDocente(insc.getRolCurso()));
        return asignacion;
    }

    public AsignacionDocente requireAssignmentWithRole(Long teacherId, Long courseId, RolDocente rol) {
        return requireAssignmentWithRole(teacherId, courseId, EnumSet.of(rol));
    }

    // Usado por GradeService en lecturas (TITULAR o AYUDANTE/AUXILIAR)
    @Transactional(readOnly = true)
    public AsignacionDocente requireAssignment(Long teacherId, Long courseId) {
        return requireAssignmentWithRole(
                teacherId,
                courseId,
                EnumSet.of(RolDocente.TITULAR, AYUDANTE)
        );
    }

    private RolDocente mapearRolCursoADeclDocente(RolCurso rolCurso) {
        if (rolCurso == null) return AYUDANTE;
        return switch (rolCurso) {
            case TITULAR -> RolDocente.TITULAR;
            // Si tu enum tiene AYUDANTE lo mapeamos directo; AUXILIAR también se mapea a AYUDANTE
            case AUXILIAR -> AYUDANTE;
            default -> AYUDANTE;
        };
    }

    // Placeholder de Curso si no queremos ir a la BD acá
    private Curso buildCursoLigero(Long courseId) {
        Curso c = new Curso();
        c.setCursoId(courseId);
        return c;
    }
}
