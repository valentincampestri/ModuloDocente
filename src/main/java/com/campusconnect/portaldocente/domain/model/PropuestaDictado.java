package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Propuesta de dictado de una materia realizada por un usuario.
 */
@Entity
@Table(name = "propuesta_dictado",
       uniqueConstraints = @UniqueConstraint(name = "uk_propuesta_docente_materia", columnNames = {"docente_id", "materia_id"}))
public class PropuestaDictado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "docente_id", nullable = false)
    private Long docenteId;

    @Column(name = "materia_id", nullable = false)
    private Long materiaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPropuesta estado;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "decidida_en")
    private LocalDateTime decididaEn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", insertable = false, updatable = false)
    private Usuario usuario;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDocenteId() { return docenteId; }
    public void setDocenteId(Long docenteId) { this.docenteId = docenteId; }

    public Long getMateriaId() { return materiaId; }
    public void setMateriaId(Long materiaId) { this.materiaId = materiaId; }

    public EstadoPropuesta getEstado() { return estado; }
    public void setEstado(EstadoPropuesta estado) { this.estado = estado; }

    public LocalDateTime getCreadaEn() { return creadaEn; }
    public void setCreadaEn(LocalDateTime creadaEn) { this.creadaEn = creadaEn; }

    public LocalDateTime getDecididaEn() { return decididaEn; }
    public void setDecididaEn(LocalDateTime decididaEn) { this.decididaEn = decididaEn; }

    public Usuario getDocente() { return usuario; }
}
