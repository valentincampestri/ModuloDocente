package com.campusconnect.portaldocente.application.dto;


import com.campusconnect.portaldocente.domain.model.Modalidad;
import com.campusconnect.portaldocente.domain.model.Turno;
import java.util.List;

public record MyCoursesDto(
    Long courseId,
    String materia,
    String comision,
    String periodo,
    Modalidad modalidad,
    String campus,
    String aula,
    String diaSemana,
    Turno turno,
    long studentCount,
    List<DocenteDto> orDefault){
    public record DocenteDto(Long teacherId, String nombre, String rol) {}
}

