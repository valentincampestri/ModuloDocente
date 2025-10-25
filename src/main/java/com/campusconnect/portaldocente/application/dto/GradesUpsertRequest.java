package com.campusconnect.portaldocente.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GradesUpsertRequest(@NotNull Long courseId,
                                  @NotEmpty List<@Valid GradeInputDto> grades) {

    public record GradeInputDto(@NotNull Long studentId, String grade) {
    }
}
