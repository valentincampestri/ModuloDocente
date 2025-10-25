package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Registro de idempotencia para operaciones de publicación (ej. notas).
 * Único: (ambito, clave)
 */
@Entity
@Table(name = "registro_idempotencia",
       uniqueConstraints = @UniqueConstraint(name = "uk_regidemp_ambito_clave", columnNames = {"ambito", "clave"}))
public class RegistroIdempotencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Clave única que identifica la operación idempotente. */
    @Column(name = "clave", nullable = false, length = 255)
    private String clave;

    /** Ámbito o categoría de la operación (ej: PUBLICACION_NOTAS). */
    @Column(name = "ambito", nullable = false, length = 100)
    private String ambito;

    /** Código HTTP resultante de la operación. */
    @Column(name = "http_status", nullable = false)
    private Integer httpStatus;

    /** Hash de la respuesta para comparar idempotencia. */
    @Column(name = "respuesta_hash", length = 255)
    private String respuestaHash;

    /** Fecha de creación del registro. */
    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getAmbito() { return ambito; }
    public void setAmbito(String ambito) { this.ambito = ambito; }

    public Integer getHttpStatus() { return httpStatus; }
    public void setHttpStatus(Integer httpStatus) { this.httpStatus = httpStatus; }

    public String getRespuestaHash() { return respuestaHash; }
    public void setRespuestaHash(String respuestaHash) { this.respuestaHash = respuestaHash; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
