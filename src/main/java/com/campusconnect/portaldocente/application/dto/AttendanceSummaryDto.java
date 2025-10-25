package com.campusconnect.portaldocente.application.dto;

import java.time.LocalDate;

public record AttendanceSummaryDto(LocalDate date,
                                   long presentes,
                                   long ausentes,
                                   long mediasFaltas) {
}
