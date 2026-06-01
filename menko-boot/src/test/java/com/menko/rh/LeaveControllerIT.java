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
@DisplayName("Tests d'intégration — LeaveController (Congés & Absences)")
class LeaveControllerIT {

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

    // Fixtures créées une seule fois pour toute la classe
    private static volatile String employeeId;
    private static volatile String unlimitedLeaveTypeId;
    private static volatile String limitedLeaveTypeId;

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

        ensureFixturesExist();
    }

    // =====================================================
    // Types de congés
    // =====================================================

    @Test
    @DisplayName("POST /balances/credit — crédite des jours et retourne 200")
    void creditBalance_returns200() throws Exception {
        String requestBody = String.format("""
                {
                    "employeeId": "%s",
                    "leaveTypeId": "%s",
                    "year": 2027,
                    "days": 10.0
                }
                """, employeeId, limitedLeaveTypeId);

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves/balances/credit", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeId").value(employeeId))
                .andExpect(jsonPath("$.data.leaveTypeId").value(limitedLeaveTypeId))
                .andExpect(jsonPath("$.data.totalDays").value(10.0));
    }

    // =====================================================
    // Soumission de congé
    // =====================================================

    @Test
    @DisplayName("POST /leaves — soumet une demande de congé (type illimité) et retourne 201 PENDING")
    void submitLeaveRequest_returns201() throws Exception {
        String requestBody = String.format("""
                {
                    "employeeId": "%s",
                    "leaveTypeId": "%s",
                    "startDate": "2027-02-08",
                    "endDate": "2027-02-10",
                    "reason": "Congé annuel"
                }
                """, employeeId, unlimitedLeaveTypeId);

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeId").value(employeeId))
                .andExpect(jsonPath("$.data.leaveTypeId").value(unlimitedLeaveTypeId))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.daysCount").value(3.0));
    }

    @Test
    @DisplayName("POST /leaves — retourne 400 si champs obligatoires manquants")
    void submitLeaveRequest_withMissingFields_returns400() throws Exception {
        String requestBody = """
                {
                    "startDate": "2027-06-01"
                }
                """;

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    // =====================================================
    // Workflow complet : PENDING → MANAGER_APPROVED → APPROVED
    // =====================================================

    @Test
    @DisplayName("Workflow complet — manager-approve puis rh-approve → statut APPROVED")
    void fullApprovalWorkflow_returnsApproved() throws Exception {
        // 1. Soumettre
        String leaveId = submitLeave("2027-03-08", "2027-03-10");

        // 2. Manager approuve
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves/{id}/manager-approve",
                        FILIALE_DIGITECH, leaveId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "comment": "Approuvé par le manager" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("MANAGER_APPROVED"))
                .andExpect(jsonPath("$.data.managerComment").value("Approuvé par le manager"));

        // 3. RH approuve
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves/{id}/rh-approve",
                        FILIALE_DIGITECH, leaveId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "comment": "Approuvé par les RH" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.rhComment").value("Approuvé par les RH"));
    }

    // =====================================================
    // Refus manager
    // =====================================================

    @Test
    @DisplayName("POST /{id}/manager-reject — refuse la demande → statut REJECTED")
    void managerRejectWorkflow_returnsRejected() throws Exception {
        String leaveId = submitLeave("2027-04-07", "2027-04-09");

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves/{id}/manager-reject",
                        FILIALE_DIGITECH, leaveId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "comment": "Période déjà occupée" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.managerComment").value("Période déjà occupée"));
    }

    // =====================================================
    // Annulation
    // =====================================================

    @Test
    @DisplayName("DELETE /{id} — annule une demande PENDING et retourne 200")
    void cancelLeaveRequest_returns200() throws Exception {
        String leaveId = submitLeave("2027-05-03", "2027-05-05");

        mockMvc.perform(delete("/api/v1/filiales/{filialeId}/leaves/{id}",
                        FILIALE_DIGITECH, leaveId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // =====================================================
    // Listes
    // =====================================================

    @Test
    @DisplayName("GET /leaves — liste les demandes de congés par filiale")
    void listLeavesByFiliale_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/leaves", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(20));
    }

    @Test
    @DisplayName("POST /leaves — retourne 401 sans token JWT")
    void submitLeaveRequest_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves", FILIALE_DIGITECH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================
    // Helpers
    // =====================================================

    private void ensureFixturesExist() throws Exception {
        if (employeeId == null) {
            String deptId = createDepartment("RH Congés IT", "RH-LV-DEPT");
            String posId  = createPosition(deptId, "Chargé de congés", "RH-LV-POS");
            employeeId = createEmployee(deptId, posId, "leave.it@menko.cm", "IT-LV-001");
        }
        if (unlimitedLeaveTypeId == null) {
            unlimitedLeaveTypeId = createLeaveType("CONGE-UNLIM-LV", "Congé illimité IT", null, 0);
        }
        if (limitedLeaveTypeId == null) {
            limitedLeaveTypeId = createLeaveType("CONGE-LIM-LV", "Congé limité IT", 30, 22);
        }
    }

    private String submitLeave(String startDate, String endDate) throws Exception {
        String requestBody = String.format("""
                {
                    "employeeId": "%s",
                    "leaveTypeId": "%s",
                    "startDate": "%s",
                    "endDate": "%s",
                    "reason": "Test IT congé"
                }
                """, employeeId, unlimitedLeaveTypeId, startDate, endDate);

        MvcResult result = mockMvc.perform(post("/api/v1/filiales/{filialeId}/leaves", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/id").asText();
    }

    private String createLeaveType(String code, String label, Integer maxDays, int defaultDays) throws Exception {
        String body = maxDays == null
                ? String.format("""
                    {
                        "code": "%s",
                        "label": "%s",
                        "paid": true,
                        "requiresMedicalCertificate": false,
                        "defaultDays": %d
                    }
                    """, code, label, defaultDays)
                : String.format("""
                    {
                        "code": "%s",
                        "label": "%s",
                        "paid": true,
                        "requiresMedicalCertificate": false,
                        "maxDaysPerYear": %d,
                        "defaultDays": %d
                    }
                    """, code, label, maxDays, defaultDays);
        MvcResult result = mockMvc.perform(post("/api/v1/leave-types")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/id").asText();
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
                    "minSalary": 300000,
                    "maxSalary": 600000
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
                    "firstName": "Alice",
                    "lastName": "Congé",
                    "dateOfBirth": "1992-03-15",
                    "gender": "FEMALE",
                    "nationality": "Camerounaise",
                    "nationalId": "%s",
                    "professionalEmail": "%s",
                    "phonePrimary": "+237670000100",
                    "city": "Yaoundé",
                    "country": "Cameroun",
                    "hireDate": "2023-01-01",
                    "contractType": "CDI",
                    "contractStartDate": "2023-01-01"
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
