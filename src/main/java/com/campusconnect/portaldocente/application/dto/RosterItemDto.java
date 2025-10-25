package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.EstadoInscripcion;

public record RosterItemDto(Long studentId, String studentName, EstadoInscripcion status) {
}
