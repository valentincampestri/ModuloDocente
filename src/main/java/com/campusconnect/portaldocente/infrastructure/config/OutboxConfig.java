package com.campusconnect.portaldocente.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración para el patrón Outbox.
 * Las propiedades pueden ser sobrescritas en application-{profile}.yml
 */
@Configuration
@ConfigurationProperties(prefix = "app.outbox")
public class OutboxConfig {
    
    /**
     * Tamaño del lote para procesamiento de eventos.
     */
    private int batchSize = 50;
    
    /**
     * Intervalo entre ejecuciones del procesamiento en milisegundos.
     */
    private long processingRate = 5000;
    
    /**
     * Retraso inicial antes de la primera ejecución en milisegundos.
     */
    private long initialDelay = 10000;
    
    /**
     * Número máximo de reintentos para procesar un evento.
     */
    private int maxRetryAttempts = 3;
    
    /**
     * Tiempo de espera entre reintentos en milisegundos.
     */
    private long retryDelay = 5000;
    
    /**
     * Número de días para conservar los eventos procesados.
     */
    private int retentionDays = 30;
    
    /**
     * Hora del día para ejecutar la limpieza (formato HH:mm).
     */
    private String cleanupTime = "01:00";
    
    /**
     * Habilita/deshabilita el procesamiento de eventos.
     */
    private boolean enabled = true;
    
    /**
     * Habilita/deshabilita la limpieza automática de eventos procesados.
     */
    private boolean cleanupEnabled = true;

    // Getters and Setters
    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public long getProcessingRate() {
        return processingRate;
    }

    public void setProcessingRate(long processingRate) {
        this.processingRate = processingRate;
    }

    public long getInitialDelay() {
        return initialDelay;
    }

    public void setInitialDelay(long initialDelay) {
        this.initialDelay = initialDelay;
    }

    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }

    public void setMaxRetryAttempts(int maxRetryAttempts) {
        this.maxRetryAttempts = maxRetryAttempts;
    }

    public long getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }

    public int getRetentionDays() {
        return retentionDays;
    }

    public void setRetentionDays(int retentionDays) {
        this.retentionDays = retentionDays;
    }

    public String getCleanupTime() {
        return cleanupTime;
    }

    public void setCleanupTime(String cleanupTime) {
        this.cleanupTime = cleanupTime;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isCleanupEnabled() {
        return cleanupEnabled;
    }

    public void setCleanupEnabled(boolean cleanupEnabled) {
        this.cleanupEnabled = cleanupEnabled;
    }
}
