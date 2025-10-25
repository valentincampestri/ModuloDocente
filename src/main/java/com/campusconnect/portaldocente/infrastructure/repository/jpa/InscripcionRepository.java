package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.EstadoInscripcion;
import com.campusconnect.portaldocente.domain.model.Inscripcion;
import com.campusconnect.portaldocente.domain.model.RolCurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    List<Inscripcion> findByCursoId(Long cursoId);

    Optional<Inscripcion> findFirstByCursoIdAndInscriptoIdAndRolCursoInAndEstado(
            Long cursoId,
            Long inscriptoId,
            Collection<RolCurso> roles,
            EstadoInscripcion estado
    );

    Optional<Inscripcion> findFirstByCursoIdAndInscriptoId(
            Long cursoId,
            Long inscriptoId

    );



    // Cursos donde el docente está inscripto (roles docentes) y por periodos
    @Query("""
           select distinct i.cursoId
           from Inscripcion i
           where i.inscriptoId = :teacherId
             and i.rolCurso in :rolesDocentes
             and i.estado = :estadoDocente
             and i.curso.periodo in :periodos
           """)
    List<Long> findDistinctCursoIdsForTeacherInPeriods(Long teacherId,
                                                       Collection<RolCurso> rolesDocentes,
                                                       EstadoInscripcion estadoDocente,
                                                       Collection<String> periodos);

    // Cantidad de alumnos REGULARES por curso (batch, para varios cursos)
    @Query("""
   select i.cursoId, count(i)
   from Inscripcion i
   where i.cursoId in :courseIds
     and i.rolCurso = com.campusconnect.portaldocente.domain.model.RolCurso.ALUMNO
     and i.estado in :estadosValidos
   group by i.cursoId
""")
    List<Object[]> countAlumnosByCursoIds(Collection<Long> courseIds,
                                          Collection<com.campusconnect.portaldocente.domain.model.EstadoInscripcion> estadosValidos);

    // Docentes activos por curso (batch)
    @Query("""
           select i
           from Inscripcion i
           where i.cursoId in :courseIds
             and i.rolCurso in :rolesDocentes
             and i.estado = com.campusconnect.portaldocente.domain.model.EstadoInscripcion.ACTIVA
           """)
    List<Inscripcion> findDocentesActivosByCursoIds(Collection<Long> courseIds,
                                                    Collection<RolCurso> rolesDocentes);

    // Diagnóstico (opcional)
    List<Inscripcion> findByCursoIdAndInscriptoId(Long cursoId, Long inscriptoId);
}

