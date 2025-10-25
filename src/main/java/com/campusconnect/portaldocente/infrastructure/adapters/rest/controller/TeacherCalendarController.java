package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.CalendarEventDto;
import com.campusconnect.portaldocente.application.service.CalendarService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
public class TeacherCalendarController {

    private final CalendarService calendarService;

    public TeacherCalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/teachers/me/calendar")
    public List<CalendarEventDto> calendar(@RequestParam(value = "from", required = false)
                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                           @RequestParam(value = "to", required = false)
                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return calendarService.getCalendar(from, to);
    }
}
