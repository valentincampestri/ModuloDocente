package com.campusconnect.portaldocente.application.dto;

public record AdminDecisionRequest(
        Long docenteId,
        Long subjectId,
        String decision,   // "APROBADA" o "RECHAZADA" (case-insensitive)
        String motivo      // opcional (hoy no se persiste)
) {}
