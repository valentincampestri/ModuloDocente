package com.campusconnect.portaldocente.infrastructure.adapters.messaging.rabbitmq;

import com.campusconnect.portaldocente.application.exception.EventPublishingException;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.infrastructure.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Implementación de DomainEventPublisher que publica eventos a través de RabbitMQ.
 * 
 * <p>Esta implementación se activa cuando la propiedad 'portal.docente.events.enabled'
 * es true (valor por defecto).</p>
 */
@Component("rabbitDomainEventPublisher")
@ConditionalOnProperty(
    prefix = "portal.docente.events", 
    name = "enabled", 
    havingValue = "true", 
    matchIfMissing = true
)
public class RabbitDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitDomainEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final RabbitConfig rabbitConfig;

    public RabbitDomainEventPublisher(RabbitTemplate rabbitTemplate, RabbitConfig rabbitConfig) {
        this.rabbitTemplate = rabbitTemplate;
        this.rabbitConfig = rabbitConfig;
    }

    @Override
    public <T> void publish(EventEnvelope<T> envelope) {
        if (envelope == null) {
            log.warn("Intento de publicar un evento nulo");
            return;
        }

        try {
            MessagePostProcessor headers = msg -> {
                // Configuración de encabezados estándar
                msg.getMessageProperties().setContentType("application/json");
                msg.getMessageProperties().setHeader("x-event-id", envelope.getEventId());
                msg.getMessageProperties().setHeader("x-event-type", envelope.getEventType());
                msg.getMessageProperties().setHeader("x-producer", envelope.getProducer());
                msg.getMessageProperties().setHeader("x-schema-version", envelope.getSchemaVersion());
                msg.getMessageProperties().setHeader("x-occurred-at", String.valueOf(envelope.getOccurredAt()));
                
                // Encabezados opcionales
                if (envelope.getCorrelationId() != null) {
                    msg.getMessageProperties().setHeader("x-correlation-id", envelope.getCorrelationId());
                }
                
                // Atributos adicionales
                if (envelope.getAttributes() != null) {
                    envelope.getAttributes().forEach((k, v) -> 
                        msg.getMessageProperties().setHeader("attr-" + k, String.valueOf(v))
                    );
                }
                
                return msg;
            };

            // Publicar el evento
            rabbitTemplate.convertAndSend(
                rabbitConfig.getExchangeName(),
                envelope.getEventType(),   // routing key basado en el tipo de evento
                envelope.getPayload(),     // solo el payload, no el envelope completo
                headers
            );
            
            log.debug("Evento publicado - ID: {}, Tipo: {}", 
                envelope.getEventId(), envelope.getEventType());
                
        } catch (Exception ex) {
            log.error("Error al publicar evento en RabbitMQ - ID: {}, Tipo: {}", 
                envelope.getEventId(), envelope.getEventType(), ex);
            throw new EventPublishingException(
                "Error al publicar en RabbitMQ: " + ex.getMessage(), ex);
        }
    }
}
