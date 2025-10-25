package com.campusconnect.portaldocente.application.dto;

import java.time.LocalDate;
import java.util.List;

public record AttendanceRecordDto(Long courseId,
                                  LocalDate date,
                                  List<AttendanceItemDto> items) {
}
