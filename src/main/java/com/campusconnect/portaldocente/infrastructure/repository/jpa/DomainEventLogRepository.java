package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.DomainEventLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Repositorio para la gestión de eventos en el patrón Outbox.
 * Permite almacenar, consultar y gestionar eventos que deben ser procesados de forma asíncrona.
 */
public interface DomainEventLogRepository extends JpaRepository<DomainEventLog, Long> {
    
    /**
     * Encuentra eventos no procesados para su publicación.
     * @param pageable Configuración de paginación
     * @return Lista de eventos pendientes de procesar
     */
    @Query("SELECT e FROM DomainEventLog e WHERE e.processed = false ORDER BY e.occurredAt")
    List<DomainEventLog> findUnprocessedEvents(Pageable pageable);
    
    /**
     * Marca un evento como procesado.
     * @param id ID del evento
     * @param processedAt Fecha de procesamiento
     */
    @Modifying
    @Transactional
    @Query("UPDATE DomainEventLog e SET e.processed = true, e.processedAt = :processedAt, " +
           "e.retryCount = e.retryCount + 1, e.lastAttemptAt = CURRENT_TIMESTAMP " +
           "WHERE e.id = :id")
    void markAsProcessed(@Param("id") Long id, @Param("processedAt") OffsetDateTime processedAt);
    
    /**
     * Actualiza el mensaje de error de un evento.
     * @param id ID del evento
     * @param errorMessage Mensaje de error
     */
    @Modifying
    @Transactional
    @Query("UPDATE DomainEventLog e SET e.errorMessage = :errorMessage, " +
           "e.lastAttemptAt = CURRENT_TIMESTAMP, e.retryCount = e.retryCount + 1 " +
           "WHERE e.id = :id")
    void updateError(@Param("id") Long id, @Param("errorMessage") String errorMessage);
    
    /**
     * Elimina eventos procesados más antiguos que la fecha especificada.
     * @param beforeDate Fecha límite para la eliminación
     * @return Número de eventos eliminados
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM DomainEventLog e WHERE e.processed = true AND e.processedAt < :beforeDate")
    int deleteProcessedBefore(@Param("beforeDate") OffsetDateTime beforeDate);
    
    /**
     * Cuenta los eventos pendientes de procesar.
     * @return Número de eventos pendientes
     */
    @Query("SELECT COUNT(e) FROM DomainEventLog e WHERE e.processed = false")
    long countPendingEvents();
    
    /**
     * Encuentra eventos que han fallado después de varios intentos.
     * @param maxRetries Número máximo de reintentos permitidos
     * @return Lista de eventos fallidos
     */
    @Query("SELECT e FROM DomainEventLog e WHERE e.processed = false AND e.retryCount >= :maxRetries")
    List<DomainEventLog> findFailedEvents(@Param("maxRetries") int maxRetries);
    
    /**
     * Encuentra eventos no procesados con reintentos menores al máximo permitido.
     * @param maxRetries Número máximo de reintentos
     * @param pageable Configuración de paginación
     * @return Lista de eventos pendientes
     */
    @Query("SELECT e FROM DomainEventLog e WHERE e.processed = false AND e.retryCount < :maxRetries ORDER BY e.occurredAt")
    List<DomainEventLog> findByProcessedFalseAndRetryCountLessThan(
            @Param("maxRetries") int maxRetries, 
            Pageable pageable);
    
    /**
     * Cuenta eventos no procesados con reintentos menores al máximo.
     * @param maxRetries Número máximo de reintentos
     * @return Número de eventos pendientes
     */
    @Query("SELECT COUNT(e) FROM DomainEventLog e WHERE e.processed = false AND e.retryCount < :maxRetries")
    long countByProcessedFalseAndRetryCountLessThan(@Param("maxRetries") int maxRetries);
    
    /**
     * Cuenta eventos fallidos (que alcanzaron el máximo de reintentos).
     * @param maxRetries Número máximo de reintentos
     * @return Número de eventos fallidos
     */
    @Query("SELECT COUNT(e) FROM DomainEventLog e WHERE e.processed = false AND e.retryCount >= :maxRetries")
    long countByProcessedFalseAndRetryCountGreaterThanEqual(@Param("maxRetries") int maxRetries);
    
    /**
     * Elimina eventos procesados anteriores a una fecha específica.
     * @param cutoffDate Fecha límite
     * @return Número de eventos eliminados
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM DomainEventLog e WHERE e.processed = true AND e.processedAt < :cutoffDate")
    int deleteByProcessedTrueAndProcessedAtBefore(@Param("cutoffDate") OffsetDateTime cutoffDate);
}
