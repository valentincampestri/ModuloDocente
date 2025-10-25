package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.EstadoFinal;

public record ActaItemDto(Long studentId,
                          String eval1,
                          String eval2,
                          String eval3,
                          String eval4,
                          Integer recupTarget,
                          String recupNota,
                          String cursadaNota,
                          String finalNota,
                          Integer asistenciaPct,
                          boolean promocionable,
                          boolean correlativasOk,
                          EstadoFinal estadoFinal,
                          String notaMateria) {
}
