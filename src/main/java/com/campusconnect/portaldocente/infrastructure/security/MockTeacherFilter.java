package com.campusconnect.portaldocente.infrastructure.security;

import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Permite atajos de autenticacin para entornos locales.
 */
@Component
public class MockTeacherFilter extends OncePerRequestFilter {

    private final PortalDocenteProperties properties;

    public MockTeacherFilter(PortalDocenteProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (properties.getJwt().isMockMode() && SecurityContextHolder.getContext().getAuthentication() == null) {
            String teacherIdHeader = request.getHeader("X-Teacher-Id");
            if (teacherIdHeader != null) {
                Long teacherId = null;
                try {
                    teacherId = Long.parseLong(teacherIdHeader);
                } catch (NumberFormatException ignored) {
                }
                String email = request.getHeader("X-Teacher-Email");
                String name = request.getHeader("X-Teacher-Name");
                List<SimpleGrantedAuthority> authorities = resolveAuthorities(request.getHeader("X-Teacher-Roles"));
                if (authorities.isEmpty()) {
                    authorities = List.of(new SimpleGrantedAuthority("ROLE_DOCENTE"));
                }
                TeacherPrincipal principal = new TeacherPrincipal(teacherId, email, name, Map.of("mock", true));
                SecurityContextHolder.getContext().setAuthentication(new TeacherAuthenticationToken(principal, authorities));
            }
        }
        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> resolveAuthorities(String header) {
        if (header == null || header.isBlank()) {
            return List.of();
        }
        return Arrays.stream(header.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(role -> role.toUpperCase(Locale.ROOT))
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
