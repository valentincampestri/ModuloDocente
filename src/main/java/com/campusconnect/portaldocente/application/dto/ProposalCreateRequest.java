package com.campusconnect.portaldocente.application.dto;

import jakarta.validation.constraints.NotNull;

public record ProposalCreateRequest(@NotNull Long subjectId) {
}
