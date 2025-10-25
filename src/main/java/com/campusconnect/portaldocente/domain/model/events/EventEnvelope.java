package com.campusconnect.portaldocente.domain.model.events;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Contenedor de eventos del dominio que incluye metadatos y el payload.
 * 
 * @param <T> Tipo del payload del evento
 */
public class EventEnvelope<T> {
    private String eventId;          // Identificador único del evento
    private String eventType;        // Tipo de evento (ej: "asistencia.registrada")
    private String producer;         // Origen del evento (ej: "teachers-portal")
    private String schemaVersion;    // Versión del esquema para compatibilidad
    private OffsetDateTime occurredAt; // Cuándo ocurrió el evento
    private String correlationId;    // ID para seguimiento entre servicios
    private Map<String, Object> attributes; // Atributos adicionales
    private T payload;               // Datos del evento

    // Constructor privado para forzar el uso del factory method
    private EventEnvelope() {}

    /**
     * Crea un nuevo EventEnvelope con los datos proporcionados.
     */
    public static <T> EventEnvelope<T> of(
            String eventType, 
            String producer, 
            String schemaVersion, 
            T payload, 
            String correlationId, 
            Map<String, Object> attributes) {
        
        EventEnvelope<T> envelope = new EventEnvelope<>();
        envelope.eventId = UUID.randomUUID().toString();
        envelope.eventType = eventType;
        envelope.producer = producer;
        envelope.schemaVersion = (schemaVersion == null ? "1.0" : schemaVersion);
        envelope.occurredAt = OffsetDateTime.now();
        envelope.correlationId = correlationId;
        envelope.attributes = attributes;
        envelope.payload = payload;
        return envelope;
    }

    /**
     * Versión simplificada para los casos más comunes.
     */
    public static <T> EventEnvelope<T> of(String eventType, String producer, T payload) {
        return of(eventType, producer, "1.0", payload, null, null);
    }

    // Getters y setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    
    public String getProducer() { return producer; }
    public void setProducer(String producer) { this.producer = producer; }
    
    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }
    
    public OffsetDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(OffsetDateTime occurredAt) { this.occurredAt = occurredAt; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    
    public Map<String, Object> getAttributes() { return attributes; }
    public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }
    
    public T getPayload() { return payload; }
    public void setPayload(T payload) { this.payload = payload; }

    @Override
    public String toString() {
        return "EventEnvelope{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", producer='" + producer + '\'' +
                ", occurredAt=" + occurredAt +
                ", correlationId='" + correlationId + '\'' +
                '}';
    }
}
