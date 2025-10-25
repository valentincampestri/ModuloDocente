package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.Turno;

import java.util.List;

public record AvailabilityBlockDto(String dayOfWeek,
                                   Turno shift,
                                   Modalidad modality,
                                   List<String> campuses) {
}
