package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Item de acta por estudiante.
 * Unico: (acta_id, student_id)
 */
@Entity
@Table(name = "acta_item",
       uniqueConstraints = @UniqueConstraint(name = "uk_actaitem_acta_student", columnNames = {"acta_id", "student_id"}),
       indexes = {
           @Index(name = "idx_actaitem_acta", columnList = "acta_id")
       })
public class ActaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acta_id", nullable = false)
    private Acta acta;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "eval1", length = 10)
    private String eval1;

    @Column(name = "eval2", length = 10)
    private String eval2;

    @Column(name = "eval3", length = 10)
    private String eval3;

    @Column(name = "eval4", length = 10)
    private String eval4;

    /** Numero de evaluacion objetivo del recuperatorio (1..4). */
    @Column(name = "recup_target")
    private Integer recupTarget;

    @Size(max = 10)
    @Column(name = "recup_nota", length = 10)
    private String recupNota;

    @Size(max = 10)
    @Column(name = "cursada_nota", length = 10)
    private String cursadaNota;

    @Size(max = 10)
    @Column(name = "final_nota", length = 10)
    private String finalNota;

    @Min(0)
    @Max(100)
    @Column(name = "asistencia_pct", nullable = false)
    private Integer asistenciaPct;

    @Column(name = "promocionable", nullable = false)
    private boolean promocionable;

    @Column(name = "correlativas_ok", nullable = false)
    private boolean correlativasOk;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_final", length = 30)
    private EstadoFinal estadoFinal;

    @Column(name = "nota_materia", length = 10)
    private String notaMateria;

    // ===== Getters/Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Acta getActa() { return acta; }
    public void setActa(Acta acta) { this.acta = acta; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getEval1() { return eval1; }
    public void setEval1(String eval1) { this.eval1 = eval1; }

    public String getEval2() { return eval2; }
    public void setEval2(String eval2) { this.eval2 = eval2; }

    public String getEval3() { return eval3; }
    public void setEval3(String eval3) { this.eval3 = eval3; }

    public String getEval4() { return eval4; }
    public void setEval4(String eval4) { this.eval4 = eval4; }

    public Integer getRecupTarget() { return recupTarget; }
    public void setRecupTarget(Integer recupTarget) { this.recupTarget = recupTarget; }

    public String getRecupNota() { return recupNota; }
    public void setRecupNota(String recupNota) { this.recupNota = recupNota; }

    public String getCursadaNota() { return cursadaNota; }
    public void setCursadaNota(String cursadaNota) { this.cursadaNota = cursadaNota; }

    public String getFinalNota() { return finalNota; }
    public void setFinalNota(String finalNota) { this.finalNota = finalNota; }

    public Integer getAsistenciaPct() { return asistenciaPct; }
    public void setAsistenciaPct(Integer asistenciaPct) { this.asistenciaPct = asistenciaPct; }

    public boolean isPromocionable() { return promocionable; }
    public void setPromocionable(boolean promocionable) { this.promocionable = promocionable; }

    public boolean isCorrelativasOk() { return correlativasOk; }
    public void setCorrelativasOk(boolean correlativasOk) { this.correlativasOk = correlativasOk; }

    public EstadoFinal getEstadoFinal() { return estadoFinal; }
    public void setEstadoFinal(EstadoFinal estadoFinal) { this.estadoFinal = estadoFinal; }

    public String getNotaMateria() { return notaMateria; }
    public void setNotaMateria(String notaMateria) { this.notaMateria = notaMateria; }

    @PrePersist
    @PreUpdate
    private void validarReglas() {
        if (recupTarget != null) {
            if (recupTarget < 1 || recupTarget > 4) {
                throw new IllegalStateException("recupTarget debe estar entre 1 y 4");
            }
            if (recupNota == null || recupNota.isBlank()) {
                throw new IllegalStateException("recupNota es requerida cuando recupTarget esta presente");
            }
        }
        if (asistenciaPct != null && (asistenciaPct < 0 || asistenciaPct > 100)) {
            throw new IllegalStateException("asistenciaPct debe estar entre 0 y 100");
        }
    }
}



