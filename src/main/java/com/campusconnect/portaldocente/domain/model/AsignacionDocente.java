package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;

/**
 * Relación de asignación de un usuario a un curso.
 * Único: (cursoId, docenteId)
 */
@Entity
@Table(name = "asignacion_docente",
       uniqueConstraints = @UniqueConstraint(name = "uk_asig_curso_docente", columnNames = {"curso_id", "docente_id"}))
public class AsignacionDocente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    @Column(name = "docente_id", nullable = false)
    private Long docenteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private RolDocente rol;

    /** Referencia opcional al curso (solo lectura, el dueño es cursoId). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", insertable = false, updatable = false)
    private Curso curso;

    /** Referencia opcional al usuario (solo lectura, el dueño es docenteId). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", insertable = false, updatable = false)
    private Usuario usuario;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public Long getDocenteId() { return docenteId; }
    public void setDocenteId(Long docenteId) { this.docenteId = docenteId; }

    public RolDocente getRol() { return rol; }
    public void setRol(RolDocente rol) { this.rol = rol; }

    public Curso getCurso() { return curso; }
    public Usuario getDocente() { return usuario; }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }
}
