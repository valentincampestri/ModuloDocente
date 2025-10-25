package com.campusconnect.portaldocente.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AttendanceItemRequest(
        @NotNull(message = "El ID del alumno es obligatorio")
        Long studentId,
        
        @NotBlank(message = "El estado de asistencia es obligatorio")
        @Pattern(regexp = "PRESENTE|AUSENTE|MEDIA_FALTA|P|A|M",
                message = "Estado inválido. Valores permitidos: PRESENTE, AUSENTE, MEDIA_FALTA")
        String status) {
}
