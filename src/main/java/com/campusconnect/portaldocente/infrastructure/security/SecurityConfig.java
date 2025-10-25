package com.campusconnect.portaldocente.infrastructure.security;

import com.campusconnect.portaldocente.infrastructure.config.PortalDocenteProperties;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;            
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Configuration
@EnableMethodSecurity
@Profile("!dev")
public class SecurityConfig {

    private final PortalDocenteProperties properties;
    private final TeacherJwtAuthenticationConverter authenticationConverter;
    private final ObjectProvider<MockTeacherFilter> mockFilterProvider;

    public SecurityConfig(PortalDocenteProperties properties,
                          TeacherJwtAuthenticationConverter authenticationConverter,
                          ObjectProvider<MockTeacherFilter> mockFilterProvider) {
        this.properties = properties;
        this.authenticationConverter = authenticationConverter;
        this.mockFilterProvider = mockFilterProvider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/api-docs/**", "/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // ← AÑADIDO
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter)));

        if (properties.getJwt().isMockMode()) {
            MockTeacherFilter mockTeacherFilter = mockFilterProvider.getIfAvailable();
            if (mockTeacherFilter != null) {
                http.addFilterBefore(mockTeacherFilter, BearerTokenAuthenticationFilter.class);
            }
        }

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Configurar origins permitidos
        configuration.setAllowedOriginPatterns(Arrays.asList(
            "http://localhost:3000",
            "https://campus-connect-front-docentes.vercel.app/"
        ));
        
        // Configurar métodos permitidos
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));
        
        // Configurar headers permitidos
        configuration.setAllowedHeaders(Arrays.asList(
            "Content-Type", "Authorization", 
            "X-Teacher-Id", "X-Teacher-Roles", 
            "X-Teacher-Email", "X-Teacher-Name"
        ));
        
        // Configurar headers expuestos
        configuration.setExposedHeaders(Arrays.asList("Location"));
        
        // Permitir credenciales
        configuration.setAllowCredentials(true);
        
        // Configurar max age
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    @Bean
    JwtDecoder jwtDecoder() {
        String secret = properties.getJwt().getHmacSecret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("portal.docente.jwt.hmac-secret no configurado");
        }
        SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }
}
