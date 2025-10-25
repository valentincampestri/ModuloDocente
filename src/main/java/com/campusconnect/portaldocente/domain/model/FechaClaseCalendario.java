package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Fecha de clase del calendario académico para un curso (espejo).
 * Único: (curso_id, fecha)
 */
@Entity
@Table(name = "fecha_clase_calendario",
       uniqueConstraints = @UniqueConstraint(name = "uk_fechacal_curso_fecha", columnNames = {"curso_id", "fecha"}))
public class FechaClaseCalendario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
}
