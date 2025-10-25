package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;


import com.campusconnect.portaldocente.application.dto.CourseDetailDto;
import com.campusconnect.portaldocente.application.dto.MyCoursesDto;

import com.campusconnect.portaldocente.application.dto.RosterItemDto;
import com.campusconnect.portaldocente.application.service.TeacherService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teaching/courses")
public class TeachingCoursesController {

    private final TeacherService teacherService;

    public TeachingCoursesController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    // --- NUEVO ENDPOINT ---
    @GetMapping("/mine")
    public List<MyCoursesDto> myCourses(
            @RequestParam(value = "term", required = false) String term,
            @RequestParam(value = "includePrevious", defaultValue = "true") boolean includePrevious
    ) {
        return teacherService.getMyCoursesByTerm(term, includePrevious);
    }



    @GetMapping("/{courseId}")
    public CourseDetailDto course(@PathVariable Long courseId) {
        return teacherService.getCourseDetail(courseId);
    }

    @GetMapping("/{courseId}/roster")
    public List<RosterItemDto> roster(@PathVariable Long courseId) {
        return teacherService.getCourseRoster(courseId);
    }
}
