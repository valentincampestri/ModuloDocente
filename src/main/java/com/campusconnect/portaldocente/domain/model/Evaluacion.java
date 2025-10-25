package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Evaluación (parcial, final o recuperatorio) de un curso.
 */
@Entity
@Table(name = "evaluacion",
       indexes = {
           @Index(name = "idx_eval_curso", columnList = "curso_id"),
           @Index(name = "idx_eval_curso_fecha", columnList = "curso_id, fecha")
       })
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assessment_id")
    private Long assessmentId;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    /** Tipo de evaluación. */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoEvaluacion tipo;


    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", insertable = false, updatable = false)
    private Curso curso;

    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public TipoEvaluacion getTipo() { return tipo; }
    public void setTipo(TipoEvaluacion tipo) { this.tipo = tipo; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Curso getCurso() { return curso; }
}
