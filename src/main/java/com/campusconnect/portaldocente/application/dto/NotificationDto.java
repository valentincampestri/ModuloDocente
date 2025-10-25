package com.campusconnect.portaldocente.application.dto;

import java.time.OffsetDateTime;

public record NotificationDto(Long notificationId,
                               String title,
                               String message,
                               String link,
                               boolean read,
                               OffsetDateTime createdAt) {
}
