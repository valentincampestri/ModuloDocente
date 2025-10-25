package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.TipoEvaluacion;
import java.time.LocalDate;
import java.util.List;
public record CalificacionCursoDto(Long assessmentId,
                                    TipoEvaluacion tipo,
                                    LocalDate fecha,
                                    List<GradeDto> grades) {
}
