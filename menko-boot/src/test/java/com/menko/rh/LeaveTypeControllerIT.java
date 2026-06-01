package com.menko.rh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.menko.rh.presentation.rest.dto.request.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
@DisplayName("Tests d'intégration — LeaveTypeController")
class LeaveTypeControllerIT {

    @Container
    @ServiceConnection
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("menko_rh_test")
            .withUsername("menko")
            .withPassword("menko_test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    private static volatile String createdLeaveTypeId;

    @BeforeEach
    void loginAsAdmin() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin@menko-rh.com", "Admin@Menko2025!");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        accessToken = body.at("/data/accessToken").asText();
        assertThat(accessToken).isNotBlank();
    }

    @Test
    @DisplayName("POST /leave-types — crée un type de congé et retourne 201")
    void createLeaveType_returns201() throws Exception {
        String requestBody = """
                {
                    "code": "CONGE-ANNUEL-IT",
                    "label": "Congé annuel IT test",
                    "paid": true,
                    "requiresMedicalCertificate": false,
                    "maxDaysPerYear": 22,
                    "defaultDays": 22
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/leave-types")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("CONGE-ANNUEL-IT"))
                .andExpect(jsonPath("$.data.label").value("Congé annuel IT test"))
                .andExpect(jsonPath("$.data.paid").value(true))
                .andExpect(jsonPath("$.data.maxDaysPerYear").value(22))
                .andExpect(jsonPath("$.data.active").value(true))
                .andReturn();

        createdLeaveTypeId = objectMapper.readTree(result.getResponse().getContentAsString())
                .at("/data/id").asText();
        assertThat(createdLeaveTypeId).isNotBlank();
    }

    @Test
    @DisplayName("POST /leave-types — normalise le code en majuscules")
    void createLeaveType_uppercasesCode() throws Exception {
        String requestBody = """
                {
                    "code": "maternite-it",
                    "label": "Congé maternité IT",
                    "paid": true,
                    "requiresMedicalCertificate": true,
                    "defaultDays": 90
                }
                """;

        mockMvc.perform(post("/api/v1/leave-types")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("MATERNITE-IT"));
    }

    @Test
    @DisplayName("POST /leave-types — retourne 400 si champs obligatoires manquants")
    void createLeaveType_withMissingFields_returns400() throws Exception {
        String requestBody = """
                {
                    "paid": true
                }
                """;

        mockMvc.perform(post("/api/v1/leave-types")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /leave-types — liste les types de congés actifs")
    void listLeaveTypes_returns200() throws Exception {
        ensureLeaveTypeExists();

        mockMvc.perform(get("/api/v1/leave-types")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("activeOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /leave-types/{id} — retourne le type de congé")
    void getLeaveTypeById_returns200() throws Exception {
        ensureLeaveTypeExists();

        mockMvc.perform(get("/api/v1/leave-types/{id}", createdLeaveTypeId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(createdLeaveTypeId))
                .andExpect(jsonPath("$.data.code").value("CONGE-ANNUEL-IT"));
    }

    @Test
    @DisplayName("PUT /leave-types/{id} — met à jour le type de congé")
    void updateLeaveType_returns200() throws Exception {
        ensureLeaveTypeExists();

        String updateBody = """
                {
                    "label": "Congé annuel IT mis à jour",
                    "paid": true,
                    "requiresMedicalCertificate": false,
                    "maxDaysPerYear": 25,
                    "defaultDays": 25,
                    "active": true
                }
                """;

        mockMvc.perform(put("/api/v1/leave-types/{id}", createdLeaveTypeId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.label").value("Congé annuel IT mis à jour"))
                .andExpect(jsonPath("$.data.maxDaysPerYear").value(25));
    }

    @Test
    @DisplayName("GET /leave-types — retourne 401 sans token JWT")
    void listLeaveTypes_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/leave-types"))
                .andExpect(status().isUnauthorized());
    }

    // ---- Helper ----

    private void ensureLeaveTypeExists() throws Exception {
        if (createdLeaveTypeId == null || createdLeaveTypeId.isBlank()) {
            String requestBody = """
                    {
                        "code": "CONGE-ANNUEL-IT",
                        "label": "Congé annuel IT test",
                        "paid": true,
                        "requiresMedicalCertificate": false,
                        "maxDaysPerYear": 22,
                        "defaultDays": 22
                    }
                    """;
            MvcResult result = mockMvc.perform(post("/api/v1/leave-types")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andReturn();
            createdLeaveTypeId = objectMapper.readTree(result.getResponse().getContentAsString())
                    .at("/data/id").asText();
        }
    }
}
