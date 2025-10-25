package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Item de asistencia de un alumno dentro de un registro de asistencia.
 * nico: (registro_asistencia_id, alumnoId)
 */
@Entity
@Table(name = "item_asistencia",
       uniqueConstraints = @UniqueConstraint(name = "uk_itemasist_registro_alumno", columnNames = {"registro_asistencia_id", "alumno_id"}),
       indexes = {
           @Index(name = "idx_itemasist_registro", columnList = "registro_asistencia_id")
       })
public class ItemAsistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "registro_asistencia_id", nullable = false)
    private Long registroAsistenciaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registro_asistencia_id", insertable = false, updatable = false)
    private RegistroAsistencia registroAsistencia;

    @Column(name = "alumno_id", nullable = false)
    private Long alumnoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoAsistencia estado;

    @Column(name = "actualizado_por", nullable = false)
    private Long actualizadoPor;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    @PrePersist
    @PreUpdate
    private void validarEstado() {
        if (estado == null) {
            throw new IllegalStateException("El estado de asistencia es obligatorio");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRegistroAsistenciaId() {
        return registroAsistenciaId;
    }

    public void setRegistroAsistenciaId(Long registroAsistenciaId) {
        this.registroAsistenciaId = registroAsistenciaId;
    }

    public RegistroAsistencia getRegistroAsistencia() {
        return registroAsistencia;
    }

    public Long getAlumnoId() {
        return alumnoId;
    }

    public void setAlumnoId(Long alumnoId) {
        this.alumnoId = alumnoId;
    }

    public EstadoAsistencia getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsistencia estado) {
        this.estado = estado;
    }

    public Long getActualizadoPor() {
        return actualizadoPor;
    }

    public void setActualizadoPor(Long actualizadoPor) {
        this.actualizadoPor = actualizadoPor;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}
