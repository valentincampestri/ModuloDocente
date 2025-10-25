package com.campusconnect.portaldocente.application.service;

import com.campusconnect.portaldocente.application.dto.NotificationDto;
import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.application.security.TeacherContext;
import com.campusconnect.portaldocente.domain.model.TeacherNotification;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.TeacherNotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final TeacherContext teacherContext;
    private final TeacherNotificationRepository notificationRepository;

    public NotificationService(TeacherContext teacherContext,
                               TeacherNotificationRepository notificationRepository) {
        this.teacherContext = teacherContext;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getNotifications() {
        Long teacherId = teacherContext.requireTeacherId();
        return notificationRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void ensureSeeded() {
        Long teacherId = teacherContext.requireTeacherId();
        if (notificationRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId).isEmpty()) {
            TeacherNotification notification = new TeacherNotification();
            notification.setTeacherId(teacherId);
            notification.setTitle("Bienvenido al Portal Usuario");
            notification.setMessage("Te avisaremos cuando haya novedades de cursos, asistencias y actas.");
            notification.setLink(null);
            notification.setRead(false);
            notification.setCreatedAt(OffsetDateTime.now());
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Long teacherId = teacherContext.requireTeacherId();
        TeacherNotification notification = notificationRepository.findByIdAndTeacherId(notificationId, teacherId)
                .orElseThrow(() -> new PortalDocenteException(ErrorCode.RESOURCE_NOT_FOUND, "Notificacin no encontrada"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationDto toDto(TeacherNotification notification) {
        return new NotificationDto(notification.getId(), notification.getTitle(), notification.getMessage(), notification.getLink(), notification.isRead(), notification.getCreatedAt());
    }
}
