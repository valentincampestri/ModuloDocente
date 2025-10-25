package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Curso dictado por la cátedra.
 */
@Entity
@Table(name = "curso")
public class Curso {

    /** Identificador del curso. */
    @Id
    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    /** Identificador de la materia (externo). */
    @Column(name = "materia_id", nullable = false)
    private Long materiaId;

    /** Nombre de la materia. */
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "materia", nullable = false, length = 255)
    private String materia;

    /** Comisión del curso (ej: 1, 2, A). */
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "comision", nullable = false, length = 50)
    private String comision;

    /** Modalidad del dictado. */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad", nullable = false, length = 20)
    private Modalidad modalidad;

    /** Campus/sede principal. */
    @Size(max = 100)
    @Column(name = "campus", nullable = false, length = 100)
    private String campus;

    /** Aula física (solo presencial). */
    @Size(max = 100)
    @Column(name = "aula", length = 100)
    private String aula;

    /** Periodo académico (ej: 2025-1). */
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "periodo", nullable = false, length = 50)
    private String periodo;

    /** Dia de la semana (ej: LUNES). */
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "dia_semana", nullable = false, length = 20)
    private String diaSemana;

    /** Turno del curso. */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "turno", nullable = false, length = 20)
    private Turno turno;

    /** Indica si el curso es promocionable. */
    @Column(name = "promocionable", nullable = false)
    private boolean promocionable;

    /**
     * Reglas:
     *  - Si modalidad = PRESENCIAL => campus requerido (no vacío) y aula requerida (no vacía)
     *  - Si modalidad = VIRTUAL => aula debe ser nula
     */
    @PrePersist
    @PreUpdate
    private void validarReglas() {
        if (modalidad == null) return; // Bean Validation también lo controla
        if (modalidad == Modalidad.PRESENCIAL) {
            if (campus == null || campus.isBlank()) {
                throw new IllegalStateException("Para modalidad PRESENCIAL, el campus es obligatorio");
            }
            if (aula == null || aula.isBlank()) {
                throw new IllegalStateException("Para modalidad PRESENCIAL, el aula es obligatoria");
            }
        } else if (modalidad == Modalidad.VIRTUAL) {
            if (aula != null && !aula.isBlank()) {
                throw new IllegalStateException("Para modalidad VIRTUAL, el aula debe ser nula");
            }
        }
    }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public Long getMateriaId() { return materiaId; }
    public void setMateriaId(Long materiaId) { this.materiaId = materiaId; }

    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }

    public String getComision() { return comision; }
    public void setComision(String comision) { this.comision = comision; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }

    public String getAula() { return aula; }
    public void setAula(String aula) { this.aula = aula; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public boolean isPromocionable() { return promocionable; }
    public void setPromocionable(boolean promocionable) { this.promocionable = promocionable; }
}
