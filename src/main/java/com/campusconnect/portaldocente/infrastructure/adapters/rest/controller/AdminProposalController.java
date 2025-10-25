package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.AdminDecisionRequest;
import com.campusconnect.portaldocente.application.dto.ProposalDto;
import com.campusconnect.portaldocente.application.service.ProposalService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/proposals")
public class AdminProposalController {

    private final ProposalService proposalService;

    public AdminProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    // Administrativo aprueba/rechaza propuesta PENDIENTE por docente+materia
    @PostMapping("/decision")
    public ProposalDto decidir(@RequestBody AdminDecisionRequest body) {
        return proposalService.adminDecide(body);
    }
}
