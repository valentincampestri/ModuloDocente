package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.TeacherCourseDto;
import com.campusconnect.portaldocente.application.dto.TeacherProfileDto;
import com.campusconnect.portaldocente.application.service.TeacherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/teachers/me")
public class TeachersController {

    private final TeacherService teacherService;

    public TeachersController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public TeacherProfileDto me() {
        return teacherService.getMyProfile();
    }

    @GetMapping("/courses")
    public List<TeacherCourseDto> courses(@RequestParam(value = "period", required = false) String period) {
        return teacherService.getMyCourses(period);
    }
}
