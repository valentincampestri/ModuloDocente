package com.campusconnect.portaldocente.application.dto;

import java.time.OffsetDateTime;

public record CalendarEventDto(String source,
                                String title,
                                OffsetDateTime start,
                                OffsetDateTime end,
                                String link,
                                String campus) {
}
