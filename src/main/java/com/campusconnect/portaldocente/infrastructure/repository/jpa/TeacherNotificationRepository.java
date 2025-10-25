package com.campusconnect.portaldocente.infrastructure.repository.jpa;

import com.campusconnect.portaldocente.domain.model.TeacherNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherNotificationRepository extends JpaRepository<TeacherNotification, Long> {
    List<TeacherNotification> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
    Optional<TeacherNotification> findByIdAndTeacherId(Long id, Long teacherId);
}
