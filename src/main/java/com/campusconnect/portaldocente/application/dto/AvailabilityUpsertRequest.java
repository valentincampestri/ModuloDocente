package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.Turno;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AvailabilityUpsertRequest(@NotEmpty List<AvailabilityInputDto> blocks) {

    public record AvailabilityInputDto(@NotNull String dayOfWeek,
                                       @NotNull Turno shift,
                                       @NotNull Modalidad modality,
                                       List<String> campuses) {
    }
}
