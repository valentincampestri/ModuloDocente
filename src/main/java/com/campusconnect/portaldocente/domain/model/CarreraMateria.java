package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Carrera o programa académico al que pertenecen las materias.
 */
@Entity
@Table(name = "carrera_materia")
public class CarreraMateria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "carrera_materia_id")
    private Long carreraMateriaId;

    @NotNull
    @Size(min = 2, max = 255)
    @Column(name = "nombre_carrera", nullable = false, length = 255)
    private String nombreCarrera;

    @Column(name = "codigo_carrera", length = 50, unique = true)
    private String codigoCarrera;

    // --- Getters y Setters ---
    public Long getCarreraMateriaId() {
        return carreraMateriaId;
    }

    public void setCarreraMateriaId(Long carreraMateriaId) {
        this.carreraMateriaId = carreraMateriaId;
    }

    public String getNombreCarrera() {
        return nombreCarrera;
    }

    public void setNombreCarrera(String nombreCarrera) {
        this.nombreCarrera = nombreCarrera;
    }

    public String getCodigoCarrera() {
        return codigoCarrera;
    }

    public void setCodigoCarrera(String codigoCarrera) {
        this.codigoCarrera = codigoCarrera;
    }
}
