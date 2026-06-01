package com.menko.rh.domain.port.in;

import java.util.List;
import java.util.UUID;

public interface EmployeeBulkUseCase {

    byte[] exportCsv(UUID filialeId);

    BulkImportResult importCsv(UUID filialeId, byte[] csvContent, UUID importedBy);

    record BulkImportResult(int created, int updated, int skipped, List<String> errors) {}
}
