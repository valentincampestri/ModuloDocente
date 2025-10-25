package com.campusconnect.portaldocente.application.event;

import com.campusconnect.portaldocente.application.ports.outbound.OutboxService;
import com.campusconnect.portaldocente.domain.model.DomainEventLog;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Servicio para publicar eventos en lote, mejorando el rendimiento
 * al reducir el número de publicaciones individuales.
 */
@Component
public class BatchEventPublisher {
    
    private static final Logger log = LoggerFactory.getLogger(BatchEventPublisher.class);

    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;
    
    public BatchEventPublisher(OutboxService outboxService, ObjectMapper objectMapper) {
        this.outboxService = outboxService;
        this.objectMapper = objectMapper;
    }

    /**
     * Procesa una lista de elementos y publica un evento por cada uno.
     * 
     * @param items Lista de elementos a procesar
     * @param eventType Tipo de evento a publicar
     * @param payloadBuilder Función que construye el payload del evento para cada elemento
     * @param <T> Tipo de los elementos
     */
    public <T> void publishIndividualEvents(List<T> items, String eventType, 
                                           java.util.function.Function<T, Map<String, Object>> payloadBuilder) {
        if (items == null || items.isEmpty()) {
            return;
        }

        log.debug("Publicando {} eventos individuales de tipo: {}", items.size(), eventType);
        
        for (T item : items) {
            try {
                Map<String, Object> payload = payloadBuilder.apply(item);
                outboxService.saveForPublishing(eventType, payload);
            } catch (Exception e) {
                log.error("Error creando evento para item: {}", item, e);
            }
        }
    }

    /**
     * Procesa una lista de elementos y publica un único evento con todos los elementos.
     * 
     * @param items Lista de elementos a incluir en el lote
     * @param eventType Tipo de evento a publicar
     * @param payloadBuilder Función que extrae los datos relevantes de cada elemento
     * @param <T> Tipo de los elementos de entrada
     * @param <R> Tipo de los elementos en el payload
     */
    public <T, R> void publishBatchEvent(List<T> items, String eventType, 
                                        java.util.function.Function<T, R> payloadBuilder) {
        if (items == null || items.isEmpty()) {
            return;
        }

        log.debug("Publicando 1 evento batch de tipo: {} con {} elementos", eventType, items.size());
        
        List<R> payloadItems = new ArrayList<>();
        for (T item : items) {
            try {
                payloadItems.add(payloadBuilder.apply(item));
            } catch (Exception e) {
                log.error("Error procesando item para evento batch: {}", item, e);
            }
        }

        if (!payloadItems.isEmpty()) {
            try {
                Map<String, Object> payload = Map.of(
                    "items", payloadItems,
                    "count", payloadItems.size(),
                    "batchId", java.util.UUID.randomUUID().toString()
                );
                outboxService.saveForPublishing(eventType, payload);
            } catch (Exception e) {
                log.error("Error publicando evento batch de tipo: {}", eventType, e);
            }
        }
    }

    /**
     * Procesa un evento desde el outbox que contiene un lote de elementos.
     * 
     * @param event Evento a procesar
     * @param itemConsumer Consumidor que procesará cada elemento del lote
     * @param itemType Clase de los elementos en el lote
     * @param <T> Tipo de los elementos
     */
    public <T> void processBatchEvent(DomainEventLog event, Consumer<T> itemConsumer, Class<T> itemType) {
        try {
            Map<String, Object> payload = objectMapper.readValue(
                event.getPayload(), 
                new TypeReference<Map<String, Object>>() {}
            );
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) payload.get("items");
            
            if (items != null) {
                log.debug("Procesando lote de {} elementos para evento: {}", items.size(), event.getEventType());
                for (Map<String, Object> item : items) {
                    try {
                        T typedItem = objectMapper.convertValue(item, itemType);
                        itemConsumer.accept(typedItem);
                    } catch (Exception e) {
                        log.error("Error procesando elemento en lote para evento: {}", event.getEventType(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error procesando evento batch: {}", event.getEventType(), e);
            throw new RuntimeException("Error procesando evento batch", e);
        }
    }
}
