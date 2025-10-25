package com.campusconnect.portaldocente.domain.ports.notificaciones;

import com.campusconnect.portaldocente.domain.model.TeacherNotification;

import java.util.List;

/**
 * Puerto para gestión de notificaciones (Core - push/listado).
 * Por ahora mock; en futuro integración con servicio Core.
 */
public interface NotificacionPort {

    /**
     * Obtiene todas las notificaciones de un docente.
     */
    List<TeacherNotification> obtenerNotificacionesDocente(Long docenteId);

    /**
     * Marca una notificación como leída.
     */
    void marcarComoLeida(Long notificacionId, Long docenteId);

    /**
     * Envía una notificación push (futura implementación).
     */
    void enviarPush(Long docenteId, String titulo, String mensaje);
}
