package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.RolDocente;
import com.campusconnect.portaldocente.domain.model.Turno;

public record TeacherCourseDto(Long courseId,
                               Long subjectId,
                               String subjectName,
                               String comision,
                               String campus,
                               String classroom,
                               String term,
                               String diaSemana,
                               Turno turno,
                               RolDocente rol) {
}
