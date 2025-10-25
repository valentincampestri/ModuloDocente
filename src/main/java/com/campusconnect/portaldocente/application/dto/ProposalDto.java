package com.campusconnect.portaldocente.application.dto;

import com.campusconnect.portaldocente.domain.model.EstadoPropuesta;

import java.time.LocalDateTime;

public record ProposalDto(Long proposalId,
                          Long subjectId,
                          EstadoPropuesta status,
                          LocalDateTime createdAt,
                          LocalDateTime decidedAt) {
}
