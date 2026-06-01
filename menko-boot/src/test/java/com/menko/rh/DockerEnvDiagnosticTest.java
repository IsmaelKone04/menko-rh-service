package com.menko.rh;

import org.junit.jupiter.api.Test;

/**
 * Diagnostic temporaire — vérifier que Surefire passe DOCKER_HOST au JVM enfant.
 * À supprimer après résolution.
 */
class DockerEnvDiagnosticTest {

    @Test
    void printDockerEnvVars() {
        String dockerHost = System.getenv("DOCKER_HOST");
        String dockerApiVersion = System.getenv("DOCKER_API_VERSION");
        System.out.println("=== DOCKER ENV DIAGNOSTIC ===");
        System.out.println("DOCKER_HOST=" + dockerHost);
        System.out.println("DOCKER_API_VERSION=" + dockerApiVersion);
        System.out.println("user.home=" + System.getProperty("user.home"));
        System.out.println("java.io.tmpdir=" + System.getProperty("java.io.tmpdir"));

        // Vérifier le contenu du fichier testcontainers.properties
        java.io.File tcProps = new java.io.File(System.getProperty("user.home"), ".testcontainers.properties");
        System.out.println("testcontainers.properties exists=" + tcProps.exists() + " path=" + tcProps.getAbsolutePath());
        if (tcProps.exists()) {
            try {
                System.out.println("Content: " + new String(java.nio.file.Files.readAllBytes(tcProps.toPath())));
            } catch (Exception e) {
                System.out.println("Cannot read: " + e.getMessage());
            }
        }
        // Tester la connexion TCP directement
        try {
            java.net.URI uri = java.net.URI.create("http://localhost:2375/version");
            java.net.URL url = uri.toURL();
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            int code = conn.getResponseCode();
            String body;
            try (java.io.InputStream is = conn.getInputStream()) {
                body = new String(is.readAllBytes());
            } finally {
                conn.disconnect();
            }
            System.out.println("TCP localhost:2375 HTTP status=" + code);
            System.out.println("Docker version response: " + body.substring(0, Math.min(200, body.length())));
        } catch (Exception e) {
            System.out.println("TCP localhost:2375 FAILED: " + e.getMessage());
        }

        // Testcontainers properties content
        try {
            System.out.println("TC props content: " + (tcProps.exists() ? new String(java.nio.file.Files.readAllBytes(tcProps.toPath())) : "NOT FOUND"));
        } catch (Exception e) {
            System.out.println("TC props read failed: " + e.getMessage());
        }
        System.out.println("============================");
    }
}
