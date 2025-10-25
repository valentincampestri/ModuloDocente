package com.campusconnect.portaldocente.infrastructure.security;

import java.util.Collections;
import java.util.Map;

/**
 * Principal autenticado, expone datos bsicos del docente.
 */
public record TeacherPrincipal(Long teacherId, String email, String name, Map<String, Object> attributes) {

    public TeacherPrincipal {
        attributes = attributes == null ? Collections.emptyMap() : Map.copyOf(attributes);
    }
}
