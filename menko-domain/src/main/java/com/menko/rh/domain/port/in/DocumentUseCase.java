package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.DocumentCategory;
import com.menko.rh.domain.model.EmployeeDocument;

import java.util.List;
import java.util.UUID;

public interface DocumentUseCase {

    record UploadDocumentCommand(
            UUID   employeeId,
            UUID   filialeId,
            UUID   categoryId,
            String fileName,
            String contentType,
            long   fileSize,
            byte[] fileBytes,
            String description,
            UUID   uploadedBy
    ) {}

    record DocumentFilter(
            UUID    employeeId,
            UUID    filialeId,
            UUID    categoryId,
            boolean activeOnly
    ) {}

    EmployeeDocument upload(UploadDocumentCommand command);

    EmployeeDocument getById(UUID documentId, UUID employeeId, UUID filialeId);

    byte[] download(UUID documentId, UUID employeeId, UUID filialeId);

    List<EmployeeDocument> listByEmployee(DocumentFilter filter);

    void archive(UUID documentId, UUID employeeId, UUID filialeId, UUID archivedBy);

    List<DocumentCategory> listCategories();
}
