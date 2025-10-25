package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

/**
 * Calificación de un alumno para una evaluación.
 * Único: (alumnoId, assessmentId)
 */
@Entity
@Table(name = "calificacion",
       uniqueConstraints = @UniqueConstraint(name = "uk_calif_alumno_assessment", columnNames = {"alumno_id", "assessment_id"}),
       indexes = {
           @Index(name = "idx_calif_assessment", columnList = "assessment_id"),
           @Index(name = "idx_calif_assessment_publicado", columnList = "assessment_id, publicado")
       })
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "alumno_id", nullable = false)
    private Long alumnoId;

    @NotNull
    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    /** Valor 0..10 | "AUSENTE" | null. */
    @Pattern(regexp = "^(10|[0-9]|AUSENTE)$", message = "Valor debe ser 0..10 o AUSENTE")
    @Size(max = 10)
    @Column(name = "valor", length = 10)
    private String valor;

    @Column(name = "publicado", nullable = false)
    private boolean publicado;

    @Column(name = "publicado_por")
    private Long publicadoPor;

    @PastOrPresent
    @Column(name = "publicado_en")
    private LocalDateTime publicadoEn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", insertable = false, updatable = false)
    private Evaluacion evaluacion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAlumnoId() { return alumnoId; }
    public void setAlumnoId(Long alumnoId) { this.alumnoId = alumnoId; }

    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }

    public boolean isPublicado() { return publicado; }
    public void setPublicado(boolean publicado) { this.publicado = publicado; }

    public Long getPublicadoPor() { return publicadoPor; }
    public void setPublicadoPor(Long publicadoPor) { this.publicadoPor = publicadoPor; }

    public LocalDateTime getPublicadoEn() { return publicadoEn; }
    public void setPublicadoEn(LocalDateTime publicadoEn) { this.publicadoEn = publicadoEn; }

    public Evaluacion getEvaluacion() { return evaluacion; }
}
