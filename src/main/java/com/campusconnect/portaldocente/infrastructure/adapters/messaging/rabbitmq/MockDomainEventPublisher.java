package com.campusconnect.portaldocente.infrastructure.adapters.messaging.rabbitmq;

import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.domain.model.DomainEventLog;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.DomainEventLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("mockDomainEventPublisher")
@ConditionalOnProperty(prefix = "portal.docente.events", name = "enabled", havingValue = "false")
public class MockDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MockDomainEventPublisher.class);

    private final DomainEventLogRepository repository;
    private final ObjectMapper objectMapper;

    public MockDomainEventPublisher(DomainEventLogRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public <T> void publish(EventEnvelope<T> envelope) {
        String json = toJson(envelope);
        DomainEventLog logEntry = new DomainEventLog();
        logEntry.setEventId(envelope.getEventId());
        logEntry.setEventType(envelope.getEventType());
        logEntry.setPayload(json);                 // guardamos el ENVELOPE completo
        logEntry.setOccurredAt(envelope.getOccurredAt());
        logEntry.setProducer(envelope.getProducer());
        repository.save(logEntry);
        log.info("[MOCK-EVENT] type={} id={} payload={}", envelope.getEventType(), envelope.getEventId(), json);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo serializar el envelope", e);
        }
    }
}
