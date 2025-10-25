package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.Turno;

public record CourseDetailDto(Long courseId,
                              Long subjectId,
                              String subjectName,
                              String comision,
                              String campus,
                              String classroom,
                              String term,
                              String diaSemana,
                              Turno turno,
                              Modalidad modalidad,
                              boolean promocionable) {
}
