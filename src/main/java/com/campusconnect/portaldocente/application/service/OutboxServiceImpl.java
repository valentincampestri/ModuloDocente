package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.exception.EventPublishingException;
import com.campusconnect.portaldocente.application.ports.outbound.OutboxService;
import com.campusconnect.portaldocente.domain.model.DomainEventLog;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.infrastructure.config.OutboxConfig;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.DomainEventLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Implementación del servicio de outbox que maneja la publicación de eventos.
 */
@Service
@org.springframework.context.annotation.Primary
public class OutboxServiceImpl implements OutboxService {
    
    private static final Logger log = LoggerFactory.getLogger(OutboxServiceImpl.class);
    
    private static final String PRODUCER = "teachers-portal";
    
    private final DomainEventLogRepository eventLogRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final OutboxConfig outboxConfig;
    private final Counter publishedEventsCounter;
    private final Counter failedEventsCounter;
    private final Counter retryEventsCounter;
    
    public OutboxServiceImpl(
            DomainEventLogRepository eventLogRepository,
            DomainEventPublisher domainEventPublisher,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            OutboxConfig outboxConfig) {
        
        this.eventLogRepository = eventLogRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
        this.outboxConfig = outboxConfig;
        
        // Initialize metrics counters
        this.publishedEventsCounter = meterRegistry.counter("outbox.events.published");
        this.failedEventsCounter = meterRegistry.counter("outbox.events.failed");
        this.retryEventsCounter = meterRegistry.counter("outbox.events.retry");
        
        log.info("OutboxService configurado con batchSize={}, maxRetries={}", 
                outboxConfig.getBatchSize(), outboxConfig.getMaxRetryAttempts());
    }
    
    @Override
    @Transactional
    public <T> String saveForPublishing(String eventType, T payload) {
        return saveForPublishing(eventType, payload, null, null);
    }
    
    @Override
    @Transactional
    public <T> String saveForPublishing(
            String eventType, 
            T payload, 
            String correlationId,
            Map<String, Object> attributes) {
            
        try {
            // Create the event envelope
            EventEnvelope<T> envelope = EventEnvelope.of(
                    eventType,
                    PRODUCER,
                    "1.0",
                    payload,
                    correlationId,
                    attributes
            );
            
            // Serialize the payload
            String payloadJson = objectMapper.writeValueAsString(payload);
            
            // Create and save the event log
            DomainEventLog eventLog = new DomainEventLog();
            eventLog.setEventId(envelope.getEventId());
            eventLog.setEventType(eventType);
            eventLog.setPayload(payloadJson);
            eventLog.setCorrelationId(correlationId);
            eventLog.setOccurredAt(OffsetDateTime.now());
            eventLog.setProcessed(false);
            eventLog.setRetryCount(0);
            eventLog.setErrorMessage(null);
            
            // Save to database
            eventLog = eventLogRepository.save(eventLog);
            
            log.debug("Evento guardado para publicación: {}", envelope);
            return eventLog.getEventId();
            
        } catch (JsonProcessingException e) {
            log.error("Error al serializar el payload del evento: {}", eventType, e);
            throw new EventPublishingException("Error al serializar el payload del evento: " + eventType, e);
        }
    }
    
    @Override
    @Scheduled(fixedRateString = "${outbox.polling-interval:5000}")
    @Transactional
    public int processPendingEvents() {
        if (!outboxConfig.isEnabled()) {
            log.debug("Procesamiento de eventos deshabilitado por configuración");
            return 0;
        }
        
        int processedCount = 0;
        
        // Process events in batches
        var pageRequest = PageRequest.of(0, outboxConfig.getBatchSize());
        var pendingEvents = eventLogRepository.findByProcessedFalseAndRetryCountLessThan(
                outboxConfig.getMaxRetryAttempts(), 
                pageRequest
        );
        
        for (DomainEventLog event : pendingEvents) {
            try {
                processSingleEvent(event);
                processedCount++;
            } catch (Exception e) {
                log.error("Error procesando evento con ID: " + event.getEventId(), e);
                handleProcessingError(event, e);
            }
        }
        
        if (processedCount > 0) {
            log.info("Procesados {} eventos pendientes", processedCount);
        }
        
        return processedCount;
    }
    
    @Retryable(
            value = {Exception.class},
            maxAttemptsExpression = "${outbox.max-retry-attempts:3}",
            backoff = @Backoff(delayExpression = "${outbox.retry-delay:1000}")
    )
    public void processSingleEvent(DomainEventLog event) {
        log.debug("Procesando evento: {}", event.getEventId());
        
        // Publish the raw event
        publishRaw(event);
        
        // Mark as processed
        event.setProcessed(true);
        event.setProcessedAt(OffsetDateTime.now());
        event.setRetryCount(event.getRetryCount() + 1);
        eventLogRepository.save(event);
        
        // Update metrics
        publishedEventsCounter.increment();
        log.debug("Evento publicado exitosamente: {}", event.getEventId());
    }
    
    @Recover
    public void recoverFromFailure(Exception e, DomainEventLog event) {
        log.error("Fallo al procesar el evento después de varios reintentos: {}", event.getEventId(), e);
        
        // Mark as failed
        event.setErrorMessage("Failed after " + event.getRetryCount() + " attempts: " + e.getMessage());
        eventLogRepository.save(event);
        
        // Update metrics
        failedEventsCounter.increment();
    }
    
    @Scheduled(cron = "${outbox.cleanup-cron:0 0 1 * * ?}")
    @Transactional
    public void cleanupOldProcessedEvents() {
        if (!outboxConfig.isCleanupEnabled()) {
            return;
        }
        
        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(outboxConfig.getRetentionDays());
        int deleted = eventLogRepository.deleteByProcessedTrueAndProcessedAtBefore(cutoffDate);
        
        if (deleted > 0) {
            log.info("Eliminados {} eventos procesados anteriores a {}", deleted, cutoffDate);
        }
    }
    
    @Override
    public long getPendingEventsCount() {
        return eventLogRepository.countByProcessedFalseAndRetryCountLessThan(
                outboxConfig.getMaxRetryAttempts()
        );
    }
    
    @Override
    public long getFailedEventsCount() {
        return eventLogRepository.countByProcessedFalseAndRetryCountGreaterThanEqual(
                outboxConfig.getMaxRetryAttempts()
        );
    }
    
    private void handleProcessingError(DomainEventLog event, Exception e) {
        log.error("Error procesando evento: {}", event.getEventId(), e);
        
        // Update retry count and error details
        int newRetryCount = event.getRetryCount() + 1;
        event.setRetryCount(newRetryCount);
        event.setErrorMessage(e.getMessage());
        
        // If max retries reached, mark as failed
        if (newRetryCount >= outboxConfig.getMaxRetryAttempts()) {
            event.setProcessed(true);
            event.setProcessedAt(OffsetDateTime.now());
            failedEventsCounter.increment();
            log.error("Máximo de reintentos alcanzado para el evento: {}", event.getEventId());
        } else {
            retryEventsCounter.increment();
            log.warn("Reintentando evento {} (intento {}/{})", 
                    event.getEventId(), 
                    newRetryCount, 
                    outboxConfig.getMaxRetryAttempts());
        }
        
        eventLogRepository.save(event);
    }
    
    private void publishRaw(DomainEventLog event) {
        try {
            // Deserialize the payload
            Map<String, Object> payload = objectMapper.readValue(
                    event.getPayload(), 
                    new TypeReference<Map<String, Object>>() {}
            );
            
            // Create the event envelope
            EventEnvelope<Map<String, Object>> envelope = EventEnvelope.of(
                    event.getEventType(),
                    PRODUCER,
                    "1.0",
                    payload,
                    event.getCorrelationId(),
                    null // Attributes not stored in the database
            );
            
            // Publish the event
            domainEventPublisher.publish(envelope);
            
        } catch (JsonProcessingException e) {
            throw new EventPublishingException("Error deserializando el payload del evento: " + event.getEventId(), e);
        } catch (Exception e) {
            throw new EventPublishingException("Error publicando el evento: " + event.getEventId(), e);
        }
    }
}
