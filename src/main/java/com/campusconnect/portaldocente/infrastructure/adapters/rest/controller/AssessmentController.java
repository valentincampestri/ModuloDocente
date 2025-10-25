package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.*;
import com.campusconnect.portaldocente.application.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/teaching")
public class AssessmentController {

    private final GradeService gradeService;

    public AssessmentController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping("/courses/{courseId}/assessments")
    public List<AssessmentDto> listAssessments(@PathVariable Long courseId) {
        return gradeService.getAssessments(courseId);
    }

    @GetMapping("/assessments/{assessmentId}/grades")
    public List<GradeDto> listGrades(@PathVariable Long assessmentId) {
        return gradeService.getGrades(assessmentId);
    }

    @PutMapping("/assessments/{assessmentId}/grades")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void upsertGrades(@PathVariable Long assessmentId, @Valid @RequestBody GradesUpsertRequest request) {
        gradeService.upsertGrades(assessmentId, request);
    }

    @PostMapping("/courses/{courseId}/assessments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentDto createAssessment(@PathVariable Long courseId,
                                          @Valid @RequestBody CreateAssessmentRequest request) {
        return gradeService.createAssessment(courseId, request);
    }


    @GetMapping("/courses/{courseId}/grades")
    public List<CalificacionCursoDto> courseGrades(@PathVariable Long courseId) {
        return gradeService.getCourseGrades(courseId);
    }

    @PostMapping("/assessments/{assessmentId}:publish")
    public GradesPublishResponse publish(@PathVariable Long assessmentId,
                                         @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        return gradeService.publishGrades(assessmentId, idempotencyKey);
    }
}
