package com.campusconnect.portaldocente.domain.ports.eventos;

import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;

/**
 * Puerto para publicar eventos del dominio.
 * 
 * <p>Este puerto define la interfaz que deben implementar los adaptadores de publicación
 * de eventos, permitiendo diferentes implementaciones (RabbitMQ, Kafka, etc.)</p>
 */
public interface DomainEventPublisher {
    
    /**
     * Publica un evento en el bus de eventos.
     * 
     * @param <T> Tipo del payload del evento
     * @param envelope Contenedor del evento con metadatos
     */
    <T> void publish(EventEnvelope<T> envelope);
    
    /**
     * Publica múltiples eventos en una sola operación atómica.
     * 
     * @param envelopes Colección de eventos a publicar
     */
    default <T> void publishAll(Iterable<EventEnvelope<T>> envelopes) {
        if (envelopes != null) {
            envelopes.forEach(this::publish);
        }
    }
}
