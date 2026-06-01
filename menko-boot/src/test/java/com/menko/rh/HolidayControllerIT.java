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
@DisplayName("Tests d'intégration — HolidayController")
class HolidayControllerIT {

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

    // IDs seeded par V2__seed_data.sql
    private static final String FILIALE_DIGITECH = "11111111-0000-0000-0000-000000000004";

    private String accessToken;
    private static volatile String createdHolidayId;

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
    @DisplayName("POST /holidays — crée un jour férié global (filialeId null) et retourne 201")
    void createHoliday_global_returns201() throws Exception {
        String requestBody = """
                {
                    "date": "2027-01-01",
                    "label": "Jour de l'An IT Test",
                    "recurring": true
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/holidays")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.label").value("Jour de l'An IT Test"))
                .andExpect(jsonPath("$.data.recurring").value(true))
                .andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.filialeId").doesNotExist())
                .andReturn();

        createdHolidayId = objectMapper.readTree(result.getResponse().getContentAsString())
                .at("/data/id").asText();
        assertThat(createdHolidayId).isNotBlank();
    }

    @Test
    @DisplayName("POST /holidays — crée un jour férié spécifique à une filiale et retourne 201")
    void createHoliday_withFiliale_returns201() throws Exception {
        String requestBody = String.format("""
                {
                    "filialeId": "%s",
                    "date": "2027-05-01",
                    "label": "Fête du Travail Digitech",
                    "recurring": true
                }
                """, FILIALE_DIGITECH);

        mockMvc.perform(post("/api/v1/holidays")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.filialeId").value(FILIALE_DIGITECH))
                .andExpect(jsonPath("$.data.label").value("Fête du Travail Digitech"));
    }

    @Test
    @DisplayName("POST /holidays — retourne 400 si date ou label manquants")
    void createHoliday_withMissingFields_returns400() throws Exception {
        String requestBody = """
                {
                    "recurring": true
                }
                """;

        mockMvc.perform(post("/api/v1/holidays")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /holidays?year=2027 — liste les jours fériés pour une année")
    void listHolidaysByYear_returns200() throws Exception {
        ensureHolidayExists();

        mockMvc.perform(get("/api/v1/holidays")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("year", "2027"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /holidays/range — liste les jours fériés sur une plage de dates")
    void listHolidaysByRange_returns200() throws Exception {
        ensureHolidayExists();

        mockMvc.perform(get("/api/v1/holidays/range")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("from", "2027-01-01")
                        .param("to", "2027-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /holidays/{id} — retourne le détail d'un jour férié")
    void getHolidayById_returns200() throws Exception {
        ensureHolidayExists();

        mockMvc.perform(get("/api/v1/holidays/{id}", createdHolidayId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(createdHolidayId))
                .andExpect(jsonPath("$.data.label").value("Jour de l'An IT Test"));
    }

    @Test
    @DisplayName("PUT /holidays/{id} — met à jour un jour férié")
    void updateHoliday_returns200() throws Exception {
        ensureHolidayExists();

        String updateBody = """
                {
                    "label": "Jour de l'An IT Mis à Jour",
                    "recurring": false,
                    "active": true
                }
                """;

        mockMvc.perform(put("/api/v1/holidays/{id}", createdHolidayId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.label").value("Jour de l'An IT Mis à Jour"))
                .andExpect(jsonPath("$.data.recurring").value(false));
    }

    @Test
    @DisplayName("GET /holidays — retourne 401 sans token JWT")
    void listHolidays_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/holidays").param("year", "2027"))
                .andExpect(status().isUnauthorized());
    }

    // ---- Helper ----

    private void ensureHolidayExists() throws Exception {
        if (createdHolidayId == null || createdHolidayId.isBlank()) {
            String requestBody = """
                    {
                        "date": "2027-01-01",
                        "label": "Jour de l'An IT Test",
                        "recurring": true
                    }
                    """;
            MvcResult result = mockMvc.perform(post("/api/v1/holidays")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andReturn();
            createdHolidayId = objectMapper.readTree(result.getResponse().getContentAsString())
                    .at("/data/id").asText();
        }
    }
}
