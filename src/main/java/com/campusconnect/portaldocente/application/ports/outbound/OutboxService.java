package com.campusconnect.portaldocente.application.ports.outbound;

import java.util.Map;

/**
 * Puerto de salida para el servicio de outbox que maneja la publicación de eventos.
 */
public interface OutboxService {
    
    /**
     * Guarda un evento para su posterior publicación asíncrona.
     *
     * @param <T> Tipo del payload del evento
     * @param eventType Tipo de evento (debe seguir convención de nombres: "dominio.accion")
     * @param payload Objeto a serializar como payload del evento
     * @return ID del evento generado
     */
    <T> String saveForPublishing(String eventType, T payload);
    
    /**
     * Guarda un evento con metadatos adicionales.
     *
     * @param <T> Tipo del payload del evento
     * @param eventType Tipo de evento (ej: "asistencia.registrada")
     * @param payload Objeto a serializar como payload
     * @param correlationId ID de correlación para seguimiento entre servicios
     * @param attributes Atributos adicionales para el evento
     * @return ID del evento generado
     */
    <T> String saveForPublishing(
            String eventType,
            T payload,
            String correlationId,
            Map<String, Object> attributes);
    
    /**
     * Procesa eventos pendientes de publicar.
     *
     * @return Número de eventos procesados exitosamente
     */
    int processPendingEvents();
    
    /**
     * Obtiene el número de eventos pendientes de procesar.
     *
     * @return Número de eventos pendientes
     */
    long getPendingEventsCount();
    
    /**
     * Obtiene el número de eventos fallidos (que superaron el máximo de reintentos).
     *
     * @return Número de eventos fallidos
     */
    long getFailedEventsCount();
    
    /**
     * Limpia eventos antiguos ya procesados.
     * Se ejecuta según la configuración programada.
     */
    void cleanupOldProcessedEvents();
}
