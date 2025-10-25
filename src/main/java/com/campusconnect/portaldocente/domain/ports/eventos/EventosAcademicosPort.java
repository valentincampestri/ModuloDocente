package com.campusconnect.portaldocente.domain.ports.eventos;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Puerto para calendario de eventos académicos (cronograma, fechas importantes).
 * Por ahora mock; en futuro integración con servicio de eventos.
 */
public interface EventosAcademicosPort {

    /**
     * Obtiene los eventos académicos del docente en un rango de fechas.
     */
    List<Map<String, Object>> obtenerEventosDocente(Long docenteId, LocalDate desde, LocalDate hasta);

    /**
     * Obtiene las fechas de clases de un curso.
     */
    List<LocalDate> obtenerFechasClase(Long cursoId);
}
