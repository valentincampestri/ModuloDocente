package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.AvailabilityBlockDto;
import com.campusconnect.portaldocente.application.dto.AvailabilityUpsertRequest;
import com.campusconnect.portaldocente.application.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/teachers/me/availability")
public class TeacherAvailabilityController {

    private final AvailabilityService availabilityService;

    public TeacherAvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public List<AvailabilityBlockDto> getAvailability() {
        return availabilityService.getAvailability();
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void replaceAvailability(@Valid @RequestBody AvailabilityUpsertRequest request) {
        availabilityService.replaceAvailability(request);
    }
}
