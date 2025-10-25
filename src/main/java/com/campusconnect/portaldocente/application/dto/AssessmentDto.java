package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.TipoEvaluacion;

import java.time.LocalDate;

public record AssessmentDto(Long assessmentId,
                             Long courseId,
                             TipoEvaluacion type,
                             LocalDate date) {
}
