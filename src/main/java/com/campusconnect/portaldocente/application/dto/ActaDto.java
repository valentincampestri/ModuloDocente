package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.EstadoActa;

import java.time.LocalDateTime;
import java.util.List;

public record ActaDto(Long actaId,
                      Long courseId,
                      String periodo,
                      EstadoActa estado,
                      LocalDateTime windowOpenAt,
                      LocalDateTime windowCloseAt,
                      LocalDateTime cerradaEn,
                      List<ActaItemDto> items) {
}
