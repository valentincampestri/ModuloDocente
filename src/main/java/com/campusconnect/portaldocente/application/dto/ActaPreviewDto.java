package com.campusconnect.portaldocente.application.dto;

import java.util.List;

public record ActaPreviewDto(Long courseId,
                             String periodo,
                             List<ActaItemDto> items) {
}
