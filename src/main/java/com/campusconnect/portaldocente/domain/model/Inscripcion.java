// src/main/java/com/campusconnect/portaldocente/domain/model/Inscripcion.java
package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "inscripcion",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inscripcion_curso_inscripto",
                columnNames = {"curso_id", "inscripto_id"}
        ),
        indexes = {
                @Index(name = "idx_inscripcion_curso", columnList = "curso_id"),
                @Index(name = "idx_inscripcion_inscripto", columnList = "inscripto_id")
        }
)
public class Inscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    /** usuario_id de la tabla usuarios (sea alumno o docente) */
    @Column(name = "inscripto_id", nullable = false)
    private Long inscriptoId;

    @Column(name = "nombre", nullable = false, length = 255)
    private String nombre;

    /** ALUMNO | TITULAR | AUXILIAR */
    @Enumerated(EnumType.STRING)
    @Column(name = "rol_curso", nullable = false, length = 20)
    private RolCurso rolCurso;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoInscripcion estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripto_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", insertable = false, updatable = false)
    private Curso curso;

    // getters/setters...

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCursoId() {
        return cursoId;
    }

    public void setCursoId(Long cursoId) {
        this.cursoId = cursoId;
    }

    public Long getInscriptoId() {
        return inscriptoId;
    }

    public void setInscriptoId(Long inscriptoId) {
        this.inscriptoId = inscriptoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public RolCurso getRolCurso() {
        return rolCurso;
    }

    public void setRolCurso(RolCurso rolCurso) {
        this.rolCurso = rolCurso;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public void setEstado(EstadoInscripcion estado) {
        this.estado = estado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    @Override
    public String toString() {
        return "Inscripcion{" +
                "id=" + id +
                ", cursoId=" + cursoId +
                ", inscriptoId=" + inscriptoId +
                ", nombre='" + nombre + '\'' +
                ", rolCurso=" + rolCurso +
                ", estado=" + estado +
                ", usuario=" + usuario +
                ", curso=" + curso +
                '}';
    }
}
