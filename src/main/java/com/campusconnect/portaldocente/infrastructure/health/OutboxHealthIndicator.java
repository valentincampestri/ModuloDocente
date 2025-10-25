package com.campusconnect.portaldocente.infrastructure.health;

import com.campusconnect.portaldocente.application.ports.outbound.OutboxService;
import com.campusconnect.portaldocente.infrastructure.config.OutboxConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Health indicator para el sistema de Outbox.
 * Reporta el estado del procesamiento de eventos y eventos pendientes/fallidos.
 */
@Component
public class OutboxHealthIndicator implements HealthIndicator {
    
    private static final Logger log = LoggerFactory.getLogger(OutboxHealthIndicator.class);
    
    private final OutboxService outboxService;
    private final OutboxConfig outboxConfig;
    
    public OutboxHealthIndicator(OutboxService outboxService, OutboxConfig outboxConfig) {
        this.outboxService = outboxService;
        this.outboxConfig = outboxConfig;
    }
    
    @Override
    public Health health() {
        try {
            if (!outboxConfig.isEnabled()) {
                return Health.up()
                        .withDetail("status", "disabled")
                        .withDetail("message", "Outbox processing is disabled")
                        .build();
            }
            
            long pendingEvents = outboxService.getPendingEventsCount();
            long failedEvents = outboxService.getFailedEventsCount();
            
            // Determinar el estado de salud
            Health.Builder healthBuilder = Health.up();
            
            // Advertencia si hay muchos eventos pendientes
            if (pendingEvents > outboxConfig.getBatchSize() * 10) {
                healthBuilder = Health.status("WARNING");
                healthBuilder.withDetail("warning", "High number of pending events");
            }
            
            // Error si hay eventos fallidos
            if (failedEvents > 0) {
                healthBuilder = Health.down();
                healthBuilder.withDetail("error", "There are failed events");
            }
            
            return healthBuilder
                    .withDetail("enabled", true)
                    .withDetail("pendingEvents", pendingEvents)
                    .withDetail("failedEvents", failedEvents)
                    .withDetail("batchSize", outboxConfig.getBatchSize())
                    .withDetail("maxRetryAttempts", outboxConfig.getMaxRetryAttempts())
                    .withDetail("retentionDays", outboxConfig.getRetentionDays())
                    .build();
                    
        } catch (Exception e) {
            log.error("Error checking outbox health", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
