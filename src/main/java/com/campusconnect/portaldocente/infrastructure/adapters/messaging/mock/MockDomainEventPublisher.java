package com.campusconnect.portaldocente.infrastructure.adapters.messaging.mock;

import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Implementación simulada de DomainEventPublisher para entornos de prueba y desarrollo.
 * 
 * <p>Esta implementación solo registra los eventos en lugar de enviarlos a un broker de mensajería real.</p>
 */
@Component("mockDomainEventPublisher")
@ConditionalOnProperty(
    prefix = "portal.docente.events", 
    name = "enabled", 
    havingValue = "false",
    matchIfMissing = false
)
public class MockDomainEventPublisher implements DomainEventPublisher {
    
    private static final Logger log = LoggerFactory.getLogger(MockDomainEventPublisher.class);

    @Override
    public <T> void publish(EventEnvelope<T> envelope) {
        if (envelope == null) {
            log.warn("Intento de publicar un evento nulo en el mock");
            return;
        }
        
        log.info("[MOCK] Publicando evento - ID: {}, Tipo: {}, Payload: {}",
            envelope.getEventId(),
            envelope.getEventType(),
            envelope.getPayload()
        );
    }

    @Override
    public <T> void publishAll(Iterable<EventEnvelope<T>> envelopes) {
        if (envelopes == null) {
            return;
        }
        
        int count = 0;
        for (EventEnvelope<T> envelope : envelopes) {
            publish(envelope);
            count++;
        }
        
        log.info("[MOCK] Publicación por lotes completada. Total de eventos: {}", count);
    }
}
