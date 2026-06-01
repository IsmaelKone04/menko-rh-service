package com.menko.rh;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@DisplayName("Test de démarrage du contexte Spring")
class SpringContextTest {

    static {
        // docker-java envoie v1.32 par défaut ; Docker Desktop 4.74+ exige >= 1.40.
        // System.setProperty est lu en priorité par DefaultDockerClientConfig avant l'env var.
        System.setProperty("DOCKER_API_VERSION", "1.47");
    }

    @Container
    @ServiceConnection
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("menko_rh_test")
            .withUsername("menko")
            .withPassword("menko_test");

    @Test
    @DisplayName("Le contexte Spring démarre correctement")
    void contextLoads() {
        // Si le contexte démarre sans exception, le test est réussi
    }
}
