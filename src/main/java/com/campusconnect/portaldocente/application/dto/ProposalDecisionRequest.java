// src/main/java/com/campusconnect/portaldocente/application/dto/ProposalDecisionRequest.java
package com.campusconnect.portaldocente.application.dto;

import jakarta.validation.constraints.NotBlank;

public record ProposalDecisionRequest(
        @NotBlank(message = "decision es obligatoria (APROBADO o RECHAZADA)")
        String decision
) {}
