package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.service.AttendanceService;
import com.campusconnect.portaldocente.domain.model.events.EventEnvelope;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador para manejar eventos de asistencia de forma asíncrona.
 * Este controlador recibe eventos publicados por el patrón Outbox
 * y los procesa en lotes para mejorar el rendimiento.
 */
@RestController
@RequestMapping("/api/events/attendance")
public class AttendanceEventController {
    
    private static final Logger log = LoggerFactory.getLogger(AttendanceEventController.class);

    private final AttendanceService attendanceService;
    private final ObjectMapper objectMapper;
    
    public AttendanceEventController(AttendanceService attendanceService, ObjectMapper objectMapper) {
        this.attendanceService = attendanceService;
        this.objectMapper = objectMapper;
    }

    /**
     * Endpoint para procesar un evento de asistencia individual.
     * Este mét.odo es llamado por el consumidor de eventos del patrón Outbox.
     */
    @PostMapping
    public ResponseEntity<Void> handleAttendanceEvent(@RequestBody EventEnvelope<Map<String, Object>> envelope) {
        try {
            Map<String, Object> payload = envelope.getPayload();
            log.debug("Procesando evento de asistencia: {}", envelope.getEventType());
            
            // Aquí podrías agregar lógica adicional de validación o enrutamiento
            // basado en el tipo de evento
            
            return ResponseEntity.accepted().build();
        } catch (Exception e) {
            log.error("Error procesando evento de asistencia: {}", envelope, e);
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    /**
     * Endpoint para procesar un lote de eventos de asistencia.
     * Este mét.odo es llamado por el consumidor de eventos del patrón Outbox.
     */
    @PostMapping("/batch")
    public ResponseEntity<Void> handleBatchAttendanceEvent(@RequestBody EventEnvelope<Map<String, Object>> envelope) {
        try {
            Map<String, Object> payload = envelope.getPayload();
            log.debug("Procesando lote de eventos de asistencia: {}", envelope.getEventType());
            
            // Aquí podrías agregar lógica adicional de validación o enrutamiento
            // basado en el tipo de evento
            
            return ResponseEntity.accepted().build();
        } catch (Exception e) {
            log.error("Error procesando lote de eventos de asistencia: {}", envelope, e);
            return ResponseEntity.unprocessableEntity().build();
        }
    }
}
