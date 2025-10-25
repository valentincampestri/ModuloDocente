package com.campusconnect.portaldocente.domain.ports.comedor;

import java.util.List;
import java.util.Map;

/**
 * Puerto para historial de comedor (reservas, horarios).
 * Por ahora mock; en futuro integración con servicio de comedor.
 */
public interface ComedorPort {

    /**
     * Obtiene el historial de reservas del comedor del docente.
     */
    List<Map<String, Object>> obtenerHistorialReservas(Long docenteId);

    /**
     * Obtiene los horarios disponibles del comedor.
     */
    List<String> obtenerHorariosDisponibles();
}
