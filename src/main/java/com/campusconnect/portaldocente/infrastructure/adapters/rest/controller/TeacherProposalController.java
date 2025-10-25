package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.ProposalCreateRequest;
import com.campusconnect.portaldocente.application.dto.ProposalDecisionRequest;
import com.campusconnect.portaldocente.application.dto.ProposalDto;
import com.campusconnect.portaldocente.application.service.ProposalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/teachers/me/proposals")
public class TeacherProposalController {

    private final ProposalService proposalService;

    public TeacherProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @GetMapping
    public List<ProposalDto> list() {
        return proposalService.getMyProposals();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProposalDto create(@Valid @RequestBody ProposalCreateRequest request) {
        return proposalService.createProposal(request);
    }


   // NUEVO: Docente borra su propuesta PENDIENTE por subjectId (query param)
  // Ej: DELETE /teachers/me/proposals?subjectId=501
    @DeleteMapping(params = "subjectId")
    public ResponseEntity<Void> deleteOwnBySubject(@RequestParam("subjectId") Long subjectId) {
        proposalService.deleteMyPendingProposalBySubject(subjectId);
        return ResponseEntity.noContent().build(); // 204
    }

    @PutMapping(value = "/{proposalId}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ProposalDto> updateState(@PathVariable Long proposalId,
                                                   @RequestBody(required = false) ProposalDecisionRequest request) {
        // Validaciones defensivas para evitar 500 por NPE
        if (request == null || request.decision() == null || request.decision().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "decision es obligatoria (APROBADO o RECHAZADA)");
        }

        ProposalDto dto = proposalService.adminDecideById(proposalId, request.decision());
        return ResponseEntity.ok(dto);
    }
}
