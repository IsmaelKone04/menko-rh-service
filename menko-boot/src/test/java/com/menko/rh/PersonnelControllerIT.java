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
@DisplayName("Tests d'intégration — Personnel (Departments, Positions, Employees)")
class PersonnelControllerIT {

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
    private static final String ADMIN_USER_ID = "44444444-0000-0000-0000-000000000001";

    private String accessToken;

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

    // =====================================================
    // DEPARTMENTS
    // =====================================================

    @Test
    @DisplayName("POST /departments — crée un département et retourne 201")
    void createDepartment_returns201() throws Exception {
        String requestBody = """
                {
                    "nom": "Ressources Humaines IT",
                    "code": "RHIT",
                    "description": "Département RH de la filiale Digitech"
                }
                """;

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.nom").value("Ressources Humaines IT"))
                .andExpect(jsonPath("$.data.code").value("RHIT"))
                .andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.filialeId").value(FILIALE_DIGITECH));
    }

    @Test
    @DisplayName("POST /departments — échoue avec 400 si nom manquant")
    void createDepartment_withMissingNom_returns400() throws Exception {
        String requestBody = """
                {
                    "code": "NXDPT"
                }
                """;

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /departments — liste les départements d'une filiale")
    void listDepartments_returns200() throws Exception {
        // Crée un département d'abord
        String requestBody = """
                { "nom": "Finance", "code": "FIN-DTECH" }
                """;
        mockMvc.perform(post("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Liste
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /departments/{id} — retourne 404 si département inexistant")
    void getDepartment_withUnknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/departments/{id}",
                        FILIALE_DIGITECH, "00000000-0000-0000-0000-000000000099")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /departments — retourne 401 sans token JWT")
    void listDepartments_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================
    // POSITIONS
    // =====================================================

    @Test
    @DisplayName("POST /positions — crée un poste et retourne 201")
    void createPosition_returns201() throws Exception {
        // Crée d'abord un département
        String deptBody = """
                { "nom": "Développement", "code": "DEV-TEST" }
                """;
        MvcResult deptResult = mockMvc.perform(post("/api/v1/filiales/{filialeId}/departments", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deptBody))
                .andExpect(status().isCreated())
                .andReturn();

        String deptId = objectMapper.readTree(deptResult.getResponse().getContentAsString())
                .at("/data/id").asText();

        String posBody = String.format("""
                {
                    "departmentId": "%s",
                    "title": "Développeur Backend",
                    "code": "DEV-BACK-SR",
                    "description": "Développeur Spring Boot",
                    "level": 3,
                    "minSalary": 500000,
                    "maxSalary": 900000
                }
                """, deptId);

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/positions", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(posBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Développeur Backend"))
                .andExpect(jsonPath("$.data.code").value("DEV-BACK-SR"))
                .andExpect(jsonPath("$.data.level").value(3))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    @DisplayName("GET /positions/{id} — retourne 404 si poste inexistant")
    void getPosition_withUnknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/positions/{id}",
                        FILIALE_DIGITECH, "00000000-0000-0000-0000-000000000099")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    // =====================================================
    // EMPLOYEES
    // =====================================================

    @Test
    @DisplayName("POST /employees — crée un employé et retourne 201")
    void createEmployee_returns201() throws Exception {
        // Crée département + position
        String deptId = createDepartment("Tech RH", "TECH-RH-EMP");
        String posId = createPosition(deptId, "Chef de Projet", "CDP-TEST");

        String empBody = String.format("""
                {
                    "userId": "%s",
                    "departmentId": "%s",
                    "positionId": "%s",
                    "firstName": "Ismael",
                    "lastName": "Koné",
                    "dateOfBirth": "1995-06-15",
                    "gender": "MALE",
                    "nationality": "Camerounaise",
                    "nationalId": "IT-TEST-001",
                    "professionalEmail": "ismael.kone@menko.cm",
                    "phonePrimary": "+237670000001",
                    "city": "Yaoundé",
                    "country": "Cameroun",
                    "hireDate": "2024-01-01",
                    "contractType": "CDI",
                    "contractStartDate": "2024-01-01"
                }
                """, ADMIN_USER_ID, deptId, posId);

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/employees", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(empBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("Ismael"))
                .andExpect(jsonPath("$.data.lastName").value("Koné"))
                .andExpect(jsonPath("$.data.employmentStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.employeeNumber").isNotEmpty());
    }

    @Test
    @DisplayName("GET /employees — liste les employés d'une filiale (paginée)")
    void listEmployees_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/employees", FILIALE_DIGITECH)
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
    @DisplayName("GET /employees/{id} — retourne 404 si employé inexistant")
    void getEmployee_withUnknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/filiales/{filialeId}/employees/{id}",
                        FILIALE_DIGITECH, "00000000-0000-0000-0000-000000000099")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /employees — échoue avec 400 si champs obligatoires manquants")
    void createEmployee_withMissingFields_returns400() throws Exception {
        String empBody = """
                {
                    "firstName": "Partiel"
                }
                """;

        mockMvc.perform(post("/api/v1/filiales/{filialeId}/employees", FILIALE_DIGITECH)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(empBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    // =====================================================
    // Helpers
    // =====================================================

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
}
