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
@DisplayName("Tests d'intégration — TimesheetController (Pointage & Présence)")
class TimesheetControllerIT {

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

    private static final String FILIALE_DIGITECH = "11111111-0000-0000-0000-000000000004";
    private static final String ADMIN_USER_ID     = "44444444-0000-0000-0000-000000000001";

    private String accessToken;

    private static volatile String employeeId;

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

        ensureEmployeeExists();
    }

    // =====================================================
    // Check-in
    // =====================================================

    @Test
    @DisplayName("POST /timesheets/check-in — enregistre une entrée et retourne 201")
    void checkIn_returns201() throws Exception {
        String requestBody = String.format("""
                {
                    "employeeId": "%s",
                    "checkIn": "2023-10-02T08:30:00"
                }
                """, employeeId);

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/timesheets/check-in", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeId").value(employeeId))
                .andExpect(jsonPath("$.data.date").value("2023-10-02"))
                .andExpect(jsonPath("$.data.status").isNotEmpty());
    }

    // =====================================================
    // Check-in + Check-out (workflow complet sur une journée)
    // =====================================================

    @Test
    @DisplayName("POST /timesheets/check-out — enregistre une sortie avec calcul des minutes travaillées")
    void checkOut_computesWorkedMinutes() throws Exception {
        // Check-in à 08h30
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/timesheets/check-in", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                { "employeeId": "%s", "checkIn": "2023-10-03T08:30:00" }
                                """, employeeId)))
                .andExpect(status().isCreated());

        // Check-out à 17h30 = 540 min totales - 60 min pause par défaut = 480 min
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/timesheets/check-out", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                    "employeeId": "%s",
                                    "date": "2023-10-03",
                                    "checkOut": "2023-10-03T17:30:00"
                                }
                                """, employeeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.workedMinutes").value(480))
                .andExpect(jsonPath("$.data.date").value("2023-10-03"));
    }

    // =====================================================
    // GET par employé et date
    // =====================================================

    @Test
    @DisplayName("GET /timesheets/employees/{id}/date/{date} — retourne la feuille de temps")
    void getTimesheetByEmployeeAndDate_returns200() throws Exception {
        // Crée d'abord un pointage
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/timesheets/check-in", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                { "employeeId": "%s", "checkIn": "2023-10-04T09:00:00" }
                                """, employeeId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/filiales/{filialeId}/timesheets/employees/{employeeId}/date/{date}",
                        FILIALE_DIGITECH, employeeId, "2023-10-04")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeId").value(employeeId))
                .andExpect(jsonPath("$.data.date").value("2023-10-04"));
    }

    // =====================================================
    // GET liste par filiale
    // =====================================================

    @Test
    @DisplayName("GET /timesheets — liste les feuilles de temps par filiale")
    void listTimesheetsByFiliale_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/timesheets", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.page").value(0));
    }

    // =====================================================
    // Saisie admin (upsert)
    // =====================================================

    @Test
    @DisplayName("PUT /timesheets/admin — saisie manuelle d'une feuille de temps et retourne 200")
    void upsertTimesheet_returns200() throws Exception {
        String requestBody = String.format("""
                {
                    "employeeId": "%s",
                    "date": "2023-10-09",
                    "checkIn": "2023-10-09T08:00:00",
                    "checkOut": "2023-10-09T17:00:00",
                    "status": "VALIDATED",
                    "notes": "Saisie manuelle IT test"
                }
                """, employeeId);

        mockMvc.perform(put("/api/v1/filiales/{filialeId}/timesheets/admin", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.date").value("2023-10-09"))
                .andExpect(jsonPath("$.data.status").value("VALIDATED"))
                .andExpect(jsonPath("$.data.notes").value("Saisie manuelle IT test"));
    }

    // =====================================================
    // Heures supplémentaires — approbation
    // =====================================================

    @Test
    @DisplayName("POST /overtime + approve — soumet et approuve une demande d'heures supplémentaires")
    void submitAndApproveOvertime_returns200() throws Exception {
        // Soumettre
        String submitBody = String.format("""
                {
                    "employeeId": "%s",
                    "date": "2023-10-10",
                    "plannedHours": 2.0,
                    "reason": "Urgence projet IT"
                }
                """, employeeId);

        MvcResult submitResult = mockMvc.perform(post("/api/v1/filiales/{filialeId}/overtime", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        String overtimeId = objectMapper.readTree(submitResult.getResponse().getContentAsString())
                .at("/data/id").asText();
        assertThat(overtimeId).isNotBlank();

        // Approuver
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/overtime/{id}/approve",
                        FILIALE_DIGITECH, overtimeId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "actualHours": 2.0, "comment": "Validé" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.actualHours").value(2.0));
    }

    // =====================================================
    // Heures supplémentaires — refus
    // =====================================================

    @Test
    @DisplayName("POST /overtime + reject — soumet et refuse une demande d'heures supplémentaires")
    void submitAndRejectOvertime_returns200() throws Exception {
        String submitBody = String.format("""
                {
                    "employeeId": "%s",
                    "date": "2023-10-11",
                    "plannedHours": 3.0,
                    "reason": "Travail weekend IT"
                }
                """, employeeId);

        MvcResult submitResult = mockMvc.perform(post("/api/v1/filiales/{filialeId}/overtime", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andReturn();

        String overtimeId = objectMapper.readTree(submitResult.getResponse().getContentAsString())
                .at("/data/id").asText();

        // Refuser
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/overtime/{id}/reject",
                        FILIALE_DIGITECH, overtimeId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "comment": "Non justifié" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.managerComment").value("Non justifié"));
    }

    // =====================================================
    // Sécurité — sans token
    // =====================================================

    @Test
    @DisplayName("POST /timesheets/check-in — retourne 401 sans token JWT")
    void checkIn_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/timesheets/check-in", FILIALE_DIGITECH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================
    // Helpers
    // =====================================================

    private void ensureEmployeeExists() throws Exception {
        if (employeeId == null) {
            String deptId = createDepartment("Pointage IT Dept", "TS-DEPT");
            String posId  = createPosition(deptId, "Technicien Pointage", "TS-POS");
            employeeId = createEmployee(deptId, posId, "timesheet.it@menko.cm", "IT-TS-001");
        }
    }

    private String createDepartment(String nom, String code) throws Exception {
        String body = String.format("""
                { "nom": "%s", "code": "%s" }
                """, nom, code);
        MvcResult result = mockMvc.perform(post("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/id").asText();
    }

    private String createPosition(String deptId, String title, String code) throws Exception {
        String body = String.format("""
                {
                    "departmentId": "%s",
                    "title": "%s",
                    "code": "%s",
                    "level": 2,
                    "minSalary": 250000,
                    "maxSalary": 500000
                }
                """, deptId, title, code);
        MvcResult result = mockMvc.perform(post("/api/v1/filiales/{filialeId}/positions", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/id").asText();
    }

    private String createEmployee(String deptId, String posId, String email, String nationalId) throws Exception {
        String body = String.format("""
                {
                    "userId": "%s",
                    "departmentId": "%s",
                    "positionId": "%s",
                    "firstName": "Bob",
                    "lastName": "Pointage",
                    "dateOfBirth": "1990-07-20",
                    "gender": "MALE",
                    "nationality": "Camerounaise",
                    "nationalId": "%s",
                    "professionalEmail": "%s",
                    "phonePrimary": "+237670000200",
                    "city": "Douala",
                    "country": "Cameroun",
                    "hireDate": "2022-06-01",
                    "contractType": "CDI",
                    "contractStartDate": "2022-06-01"
                }
                """, ADMIN_USER_ID, deptId, posId, nationalId, email);
        MvcResult result = mockMvc.perform(post("/api/v1/filiales/{filialeId}/employees", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/id").asText();
    }
}
