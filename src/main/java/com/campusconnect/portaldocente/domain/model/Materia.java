package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Materia académica que pertenece a una o más carreras.
 */
@Entity
@Table(name = "materia")
public class Materia {

    /** Identificador único de la materia. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "materia_id")
    private Long materiaId;

    /** Nombre de la materia. */
    @NotNull
    @Size(min = 2, max = 255)
    @Column(name = "nombre_materia", nullable = false, length = 255)
    private String nombreMateria;

    /** Relación con la carrera a la que pertenece la materia. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrera_materia_id", nullable = false)
    private CarreraMateria carreraMateria;

    // --- Getters y Setters ---
    public Long getMateriaId() {
        return materiaId;
    }

    public void setMateriaId(Long materiaId) {
        this.materiaId = materiaId;
    }

    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    public CarreraMateria getCarreraMateria() {
        return carreraMateria;
    }

    public void setCarreraMateria(CarreraMateria carreraMateria) {
        this.carreraMateria = carreraMateria;
    }
}
