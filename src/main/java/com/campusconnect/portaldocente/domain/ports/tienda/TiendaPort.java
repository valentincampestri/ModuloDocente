package com.campusconnect.portaldocente.domain.ports.tienda;

import java.util.List;
import java.util.Map;

/**
 * Puerto para historial de compras en tienda.
 * Por ahora mock; en futuro integración con servicio de tienda.
 */
public interface TiendaPort {

    /**
     * Obtiene el historial de pedidos de la tienda del docente.
     */
    List<Map<String, Object>> obtenerHistorialPedidos(Long docenteId);
}
