package com.campusconnect.portaldocente.infrastructure.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Convierte el JWT en un {@link TeacherAuthenticationToken}.
 */
@Component
public class TeacherJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String DEFAULT_ROLE = "ROLE_DOCENTE";

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Map<String, Object> claims = jwt.getClaims();
        Long teacherId = parseLong(claims.getOrDefault("teacher_id", claims.get("sub")));
        String email = optionalString(claims.get("email"));
        String name = optionalString(claims.getOrDefault("name", claims.get("given_name")));
        Collection<? extends GrantedAuthority> authorities = extractAuthorities(jwt);
        Map<String, Object> attributes = new HashMap<>(claims);
        TeacherPrincipal principal = new TeacherPrincipal(teacherId, email, name, attributes);
        return new TeacherAuthenticationToken(principal, authorities);
    }

    private Collection<? extends GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<String> roles = new HashSet<>();
        roles.addAll(extractStringList(jwt.getClaim("roles")));
        roles.addAll(extractStringList(jwt.getClaim("authorities")));
        roles.addAll(extractStringList(jwt.getClaim("teacher_roles")));
        String scope = jwt.getClaimAsString("scope");
        if (scope != null) {
            roles.addAll(Arrays.stream(scope.split(" ")).collect(Collectors.toSet()));
        }
        if (roles.isEmpty()) {
            roles.add(DEFAULT_ROLE);
        }
        return roles.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase(Locale.ROOT))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }

    private List<String> extractStringList(Object claim) {
        if (claim == null) {
            return List.of();
        }
        if (claim instanceof Collection<?>) {
            return ((Collection<?>) claim).stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return List.of(claim.toString());
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        String text = value.toString();
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String optionalString(Object value) {
        return value == null ? null : value.toString();
    }
}
