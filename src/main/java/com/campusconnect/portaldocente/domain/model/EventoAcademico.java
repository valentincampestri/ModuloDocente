package com.campusconnect.portaldocente.domain.model;

import java.time.LocalDateTime;

/**
 * DTO de Evento académico (espejo externo). No persistente.
 */
public class EventoAcademico {

    private Long id;

    private String externalId;

    private LocalDateTime fechaHora;

    private String titulo;

    private String campus;

    private String link;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
}
