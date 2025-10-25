package com.campusconnect.portaldocente.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AttendanceUpsertRequest(@NotEmpty List<@Valid AttendanceItemRequest> items) {
}
