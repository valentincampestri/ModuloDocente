package com.campusconnect.portaldocente.domain.ports.backoffice;

import com.campusconnect.portaldocente.domain.model.Curso;

import java.util.List;

/**
 * Puerto para integración con Backoffice (asignación de cursos/roles, sede, aula, materias, evaluaciones).
 * Por ahora mock; en futuro integración con servicio de Backoffice.
 */
public interface CursosPort {

    /**
     * Obtiene los cursos asignados a un docente.
     */
    List<Curso> obtenerCursosDocente(Long docenteId);

    /**
     * Obtiene información detallada de un curso (sede, aula, horarios).
     */
    Curso obtenerDetalleCurso(Long cursoId);

    /**
     * Obtiene las materias y tipos de evaluación configurados para un curso.
     */
    List<String> obtenerTiposEvaluacion(Long cursoId);
}
