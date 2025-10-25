package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.EstadoAsistencia;

public class ItemAsistenciaDto {
    private Long id;
    private Long alumnoId;
    private EstadoAsistencia estado;

    public ItemAsistenciaDto() {}

    public ItemAsistenciaDto(Long id, Long alumnoId, EstadoAsistencia estado) {
        this.id = id;
        this.alumnoId = alumnoId;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAlumnoId() { return alumnoId; }
    public void setAlumnoId(Long alumnoId) { this.alumnoId = alumnoId; }
    public EstadoAsistencia getEstado() { return estado; }
    public void setEstado(EstadoAsistencia estado) { this.estado = estado; }
}
