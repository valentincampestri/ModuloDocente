package com.campusconnect.portaldocente.application.dto;

public record TeacherProfileDto(Long teacherId, String email, String name, boolean activo, String role) {
}
