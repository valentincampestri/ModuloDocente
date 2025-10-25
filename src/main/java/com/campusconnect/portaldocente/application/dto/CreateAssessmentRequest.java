package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.TipoEvaluacion;

import java.time.LocalDate;

public record CreateAssessmentRequest(
        TipoEvaluacion tipo,
        LocalDate fecha
) {

}
