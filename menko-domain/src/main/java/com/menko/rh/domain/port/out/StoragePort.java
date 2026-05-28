package com.menko.rh.domain.port.out;

/**
 * Abstraction du stockage de fichiers binaires.
 * Implémentation locale en phase 3 ; S3-ready via remplacement de l'adaptateur.
 */
public interface StoragePort {

    /**
     * Persiste les octets à l'emplacement indiqué par storagePath.
     * Le storagePath est fourni par generatePath() — l'appelant ne le construit pas.
     */
    void store(String storagePath, byte[] content, String contentType);

    byte[] retrieve(String storagePath);

    void delete(String storagePath);

    /**
     * Génère un chemin de stockage déterministe et unique.
     * Format : {employeeId}/{categoryCode}/v{version}/{fileName}
     */
    String generatePath(String employeeId, String categoryCode, int version, String fileName);
}
