package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.ActaDto;
import com.campusconnect.portaldocente.application.dto.ActaPreviewDto;
import com.campusconnect.portaldocente.application.service.ActaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/teaching/courses/{courseId}")
public class ActaController {

    private final ActaService actaService;

    public ActaController(ActaService actaService) {
        this.actaService = actaService;
    }

    @GetMapping("/acts")
    public List<ActaDto> list(@PathVariable Long courseId) {
        return actaService.getActs(courseId);
    }

    @GetMapping("/acts:preview")
    public ActaPreviewDto preview(@PathVariable Long courseId) {
        return actaService.previewAct(courseId);
    }

    @PostMapping("/acts:confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public ActaDto confirm(@PathVariable Long courseId) {
        return actaService.confirmAct(courseId);
    }
}
