package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.NotificationDto;
import com.campusconnect.portaldocente.application.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/teachers/me/notifications")
public class TeacherNotificationController {

    private final NotificationService notificationService;

    public TeacherNotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationDto> list() {
        notificationService.ensureSeeded();
        return notificationService.getNotifications();
    }

    @PostMapping("/{notificationId}:read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
    }
}
