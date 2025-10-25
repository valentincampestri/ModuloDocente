package com.campusconnect.portaldocente.application.dto;

import java.time.OffsetDateTime;

public record CanteenReservationDto(Long reservationId,
                                    OffsetDateTime scheduledAt,
                                    String menu,
                                    String campus,
                                    String status) {
}
