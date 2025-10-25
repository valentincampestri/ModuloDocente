package com.campusconnect.portaldocente.smoke;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Smoke tests básicos para verificar que la aplicación levanta correctamente
 * y los endpoints críticos están accesibles.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SmokeTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Health endpoint debe responder con status UP")
    void healthEndpointWorks() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Swagger UI debe estar accesible")
    void swaggerUiAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("OpenAPI docs debe estar disponible")
    void openApiDocsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }

    @Test
    @DisplayName("GET /teachers/me debe requerir autenticación")
    void getMeRequiresAuth() throws Exception {
        mockMvc.perform(get("/teachers/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /auth/login endpoint debe existir")
    void loginEndpointExists() throws Exception {
        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isMethodNotAllowed()); // GET not allowed, but endpoint exists
    }
}
