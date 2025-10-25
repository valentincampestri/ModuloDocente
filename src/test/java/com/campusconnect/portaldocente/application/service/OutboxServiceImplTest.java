package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.exception.EventPublishingException;
import com.campusconnect.portaldocente.domain.model.DomainEventLog;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.campusconnect.portaldocente.domain.ports.eventos.DomainEventPublisher;
import com.campusconnect.portaldocente.infrastructure.config.OutboxConfig;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.DomainEventLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxServiceImplTest {

    @Mock
    private DomainEventLogRepository eventLogRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    private OutboxConfig outboxConfig;
    private ObjectMapper objectMapper;
    private OutboxServiceImpl outboxService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        outboxConfig = new OutboxConfig();
        outboxConfig.setEnabled(true);
        outboxConfig.setBatchSize(50);
        outboxConfig.setMaxRetryAttempts(3);
        outboxConfig.setRetentionDays(30);
        outboxConfig.setCleanupEnabled(true);

        when(meterRegistry.counter(anyString())).thenReturn(counter);
        when(meterRegistry.counter(anyString(), anyString(), anyString())).thenReturn(counter);

        outboxService = new OutboxServiceImpl(
                eventLogRepository,
                domainEventPublisher,
                objectMapper,
                meterRegistry,
                outboxConfig
        );
    }

    @Test
    void shouldSaveEventForPublishing() {
        // Given
        TestEvent testEvent = new TestEvent("test-value");
        when(eventLogRepository.save(any(DomainEventLog.class)))
                .thenAnswer(invocation -> {
                    DomainEventLog event = invocation.getArgument(0);
                    event.setId(1L);
                    return event;
                });

        // When
        String eventId = outboxService.saveForPublishing("test.event", testEvent);

        // Then
        assertThat(eventId).isNotNull();
        
        ArgumentCaptor<DomainEventLog> captor = ArgumentCaptor.forClass(DomainEventLog.class);
        verify(eventLogRepository).save(captor.capture());
        
        DomainEventLog savedEvent = captor.getValue();
        assertThat(savedEvent.getEventType()).isEqualTo("test.event");
        assertThat(savedEvent.isProcessed()).isFalse();
        assertThat(savedEvent.getRetryCount()).isEqualTo(0);
    }

    @Test
    void shouldSaveEventWithMetadata() {
        // Given
        TestEvent testEvent = new TestEvent("test-value");
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("priority", "high");
        
        when(eventLogRepository.save(any(DomainEventLog.class)))
                .thenAnswer(invocation -> {
                    DomainEventLog event = invocation.getArgument(0);
                    event.setId(1L);
                    return event;
                });

        // When
        String eventId = outboxService.saveForPublishing(
                "test.event", 
                testEvent, 
                "correlation-123", 
                attributes
        );

        // Then
        assertThat(eventId).isNotNull();
        
        ArgumentCaptor<DomainEventLog> captor = ArgumentCaptor.forClass(DomainEventLog.class);
        verify(eventLogRepository).save(captor.capture());
        
        DomainEventLog savedEvent = captor.getValue();
        assertThat(savedEvent.getCorrelationId()).isEqualTo("correlation-123");
    }

    @Test
    void shouldProcessPendingEventsSuccessfully() {
        // Given
        DomainEventLog event = createTestEvent();
        when(eventLogRepository.findByProcessedFalseAndRetryCountLessThan(
                anyInt(), 
                any(PageRequest.class)
        )).thenReturn(Collections.singletonList(event));

        // When
        int processedCount = outboxService.processPendingEvents();

        // Then
        assertThat(processedCount).isEqualTo(1);
        verify(domainEventPublisher).publish(any(EventEnvelope.class));
        verify(eventLogRepository, times(2)).save(any(DomainEventLog.class));
    }

    @Test
    void shouldReturnZeroWhenDisabled() {
        // Given
        outboxConfig.setEnabled(false);

        // When
        int processedCount = outboxService.processPendingEvents();

        // Then
        assertThat(processedCount).isZero();
        verify(eventLogRepository, never()).findByProcessedFalseAndRetryCountLessThan(
                anyInt(), 
                any(PageRequest.class)
        );
    }

    @Test
    void shouldGetPendingEventsCount() {
        // Given
        when(eventLogRepository.countByProcessedFalseAndRetryCountLessThan(anyInt()))
                .thenReturn(5L);

        // When
        long count = outboxService.getPendingEventsCount();

        // Then
        assertThat(count).isEqualTo(5L);
    }

    @Test
    void shouldGetFailedEventsCount() {
        // Given
        when(eventLogRepository.countByProcessedFalseAndRetryCountGreaterThanEqual(anyInt()))
                .thenReturn(2L);

        // When
        long count = outboxService.getFailedEventsCount();

        // Then
        assertThat(count).isEqualTo(2L);
    }

    private DomainEventLog createTestEvent() {
        DomainEventLog event = new DomainEventLog();
        event.setId(1L);
        event.setEventId("test-event-id");
        event.setEventType("test.event");
        event.setPayload("{\"value\":\"test\"}");
        event.setProcessed(false);
        event.setRetryCount(0);
        return event;
    }

    // Test event class
    static class TestEvent {
        private String value;

        public TestEvent() {}

        public TestEvent(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
