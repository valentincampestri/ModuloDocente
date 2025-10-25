package com.campusconnect.portaldocente.application.dto;

import java.time.OffsetDateTime;

public record GradesPublishResponse(Long assessmentId,
                                    int publishedCount,
                                    OffsetDateTime publishedAt) {
}
