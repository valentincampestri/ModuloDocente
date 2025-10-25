package com.campusconnect.portaldocente.application.security;

import com.campusconnect.portaldocente.application.exception.ErrorCode;
import com.campusconnect.portaldocente.application.exception.PortalDocenteException;
import com.campusconnect.portaldocente.infrastructure.security.TeacherAuthenticationToken;
import com.campusconnect.portaldocente.infrastructure.security.TeacherPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Exposicion conveniente del docente autenticado.
 */
@Component
public class TeacherContext {

    public TeacherPrincipal requirePrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof TeacherAuthenticationToken teacherToken) {
            return teacherToken.getTeacherPrincipal();
        }
        throw new PortalDocenteException(ErrorCode.TEACHER_NOT_FOUND, "No se pudo resolver el docente autenticado.");
    }

    public Long requireTeacherId() {
        TeacherPrincipal principal = requirePrincipal();
        Long teacherId = principal.teacherId();
        if (teacherId == null) {
            throw new PortalDocenteException(ErrorCode.TEACHER_NOT_FOUND, "teacher_id ausente en el token.");
        }
        return teacherId;
    }
}
