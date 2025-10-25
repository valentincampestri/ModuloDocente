package com.campusconnect.portaldocente.infrastructure.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Authentication personalizado que porta al docente autenticado.
 */
public class TeacherAuthenticationToken extends AbstractAuthenticationToken {

    private final TeacherPrincipal principal;

    public TeacherAuthenticationToken(TeacherPrincipal principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    public TeacherPrincipal getTeacherPrincipal() {
        return principal;
    }
}
