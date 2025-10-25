package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Bloque de disponibilidad horaria declarada por un usuario.
 * Reglas:
 *  - Si modalidad = PRESENCIAL => sedes >= 1
 *  - Si modalidad = VIRTUAL => sedes vacías
 * Único: (docenteId, diaSemana, turno, modalidad)
 */
@Entity
@Table(name = "bloque_disponibilidad",
       uniqueConstraints = @UniqueConstraint(name = "uk_disp_docente_dia_turno_mod",
               columnNames = {"docente_id", "dia_semana", "turno", "modalidad"}))
public class BloqueDisponibilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "docente_id", nullable = false)
    private Long docenteId;

    @Column(name = "dia_semana", nullable = false, length = 20)
    private String diaSemana;

    @Enumerated(EnumType.STRING)
    @Column(name = "turno", nullable = false, length = 20)
    private Turno turno;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad", nullable = false, length = 20)
    private Modalidad modalidad;

    /** Lista de códigos de sede/campus disponibles (solo para presencial). */
    @ElementCollection
    @CollectionTable(
            name = "bloque_disponibilidad_sedes",
            joinColumns = @JoinColumn(name = "bloque_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_bloque_sede", columnNames = {"bloque_id", "sede"})
    )
    @Column(name = "sede", length = 100, nullable = false)
    private List<String> sedes = new ArrayList<>();

    /** Referencia opcional al usuario (solo lectura, el dueño es docenteId). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", insertable = false, updatable = false)
    private Usuario usuario;

    /**
     * Valida las reglas de negocio de sedes según la modalidad.
     */
    @PrePersist
    @PreUpdate
    private void validarReglas() {
        if (modalidad == null) return;
        if (modalidad == Modalidad.PRESENCIAL) {
            if (sedes == null || sedes.isEmpty()) {
                throw new IllegalStateException("Para modalidad PRESENCIAL, debe especificarse al menos una sede");
            }
        } else if (modalidad == Modalidad.VIRTUAL) {
            if (sedes != null && !sedes.isEmpty()) {
                throw new IllegalStateException("Para modalidad VIRTUAL, la lista de sedes debe estar vacía");
            }
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDocenteId() { return docenteId; }
    public void setDocenteId(Long docenteId) { this.docenteId = docenteId; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public List<String> getSedes() { return sedes; }
    public void setSedes(List<String> sedes) { this.sedes = sedes; }

    public Usuario getDocente() { return usuario; }
}
