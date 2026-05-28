package com.menko.rh.infrastructure.storage;

import com.menko.rh.domain.exception.DocumentUploadException;
import com.menko.rh.domain.port.out.StoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Slf4j
@Component
public class LocalFileStorageAdapter implements StoragePort {

    private final Path baseDir;

    public LocalFileStorageAdapter(
            @Value("${app.storage.base-dir:${user.home}/menko-rh/documents}") String baseDirPath) {
        this.baseDir = Paths.get(baseDirPath).toAbsolutePath().normalize();
        initBaseDir();
    }

    @Override
    public void store(String storagePath, byte[] content, String contentType) {
        Path target = resolve(storagePath);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.debug("Fichier stocké : {}", target);
        } catch (IOException e) {
            throw new DocumentUploadException("Échec du stockage fichier : " + e.getMessage());
        }
    }

    @Override
    public byte[] retrieve(String storagePath) {
        Path target = resolve(storagePath);
        try {
            return Files.readAllBytes(target);
        } catch (IOException e) {
            throw new DocumentUploadException("Fichier inaccessible : " + storagePath);
        }
    }

    @Override
    public void delete(String storagePath) {
        Path target = resolve(storagePath);
        try {
            Files.deleteIfExists(target);
            log.debug("Fichier supprimé : {}", target);
        } catch (IOException e) {
            log.warn("Impossible de supprimer le fichier : {}", target);
        }
    }

    @Override
    public String generatePath(String employeeId, String categoryCode, int version, String fileName) {
        String sanitized = sanitize(fileName);
        return String.join("/", employeeId, categoryCode.toLowerCase(), "v" + version, sanitized);
    }

    // ---- Helpers ----

    private Path resolve(String storagePath) {
        Path resolved = baseDir.resolve(storagePath).normalize();
        // Protection path traversal
        if (!resolved.startsWith(baseDir)) {
            throw new DocumentUploadException("Chemin de stockage invalide (path traversal détecté)");
        }
        return resolved;
    }

    private void initBaseDir() {
        try {
            Files.createDirectories(baseDir);
            log.info("Répertoire de stockage : {}", baseDir);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de créer le répertoire de stockage : " + baseDir, e);
        }
    }

    private String sanitize(String fileName) {
        // Conserve uniquement alphanum, tirets, underscores, points
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
