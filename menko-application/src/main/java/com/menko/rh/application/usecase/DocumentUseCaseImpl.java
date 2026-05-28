package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DocumentCategoryNotFoundException;
import com.menko.rh.domain.exception.DocumentNotFoundException;
import com.menko.rh.domain.exception.DocumentUploadException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.DocumentCategory;
import com.menko.rh.domain.model.EmployeeDocument;
import com.menko.rh.domain.port.in.DocumentUseCase;
import com.menko.rh.domain.port.out.DocumentRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.StoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentUseCaseImpl implements DocumentUseCase {

    private static final long   MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 Mo
    private static final Set<String> ALLOWED_TYPES  = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "image/jpeg",
            "image/png"
    );

    private final DocumentRepositoryPort documentRepository;
    private final EmployeeRepositoryPort employeeRepository;
    private final StoragePort            storagePort;

    @Override
    @Transactional
    public EmployeeDocument upload(UploadDocumentCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());

        DocumentCategory category = documentRepository.findCategoryById(command.categoryId())
                .orElseThrow(() -> new DocumentCategoryNotFoundException(command.categoryId().toString()));

        validateFile(command.fileName(), command.contentType(), command.fileSize());

        int existingVersions = documentRepository.countVersions(command.employeeId(), command.categoryId());
        int newVersion = existingVersions + 1;

        documentRepository.deactivatePreviousVersions(command.employeeId(), command.categoryId());

        String storagePath = storagePort.generatePath(
                command.employeeId().toString(),
                category.getCode(),
                newVersion,
                command.fileName()
        );

        storagePort.store(storagePath, command.fileBytes(), command.contentType());

        EmployeeDocument document = EmployeeDocument.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .categoryId(command.categoryId())
                .fileName(command.fileName())
                .filePath(storagePath)
                .contentType(command.contentType())
                .fileSize(command.fileSize())
                .version(newVersion)
                .isActive(true)
                .description(command.description())
                .uploadedBy(command.uploadedBy())
                .uploadedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        EmployeeDocument saved = documentRepository.save(document);
        log.info("Document uploaded: employeeId={}, categoryId={}, version={}, path={}",
                command.employeeId(), command.categoryId(), newVersion, storagePath);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDocument getById(UUID documentId, UUID employeeId, UUID filialeId) {
        validateEmployee(employeeId, filialeId);
        return documentRepository.findById(documentId)
                .filter(d -> d.getEmployeeId().equals(employeeId))
                .orElseThrow(() -> new DocumentNotFoundException(documentId));
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] download(UUID documentId, UUID employeeId, UUID filialeId) {
        EmployeeDocument document = getById(documentId, employeeId, filialeId);
        return storagePort.retrieve(document.getFilePath());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDocument> listByEmployee(DocumentFilter filter) {
        validateEmployee(filter.employeeId(), filter.filialeId());

        if (filter.categoryId() != null) {
            return documentRepository.findByEmployeeAndCategory(
                    filter.employeeId(), filter.categoryId(), filter.activeOnly());
        }
        return documentRepository.findByEmployee(filter.employeeId(), filter.activeOnly());
    }

    @Override
    @Transactional
    public void archive(UUID documentId, UUID employeeId, UUID filialeId, UUID archivedBy) {
        validateEmployee(employeeId, filialeId);

        EmployeeDocument document = documentRepository.findById(documentId)
                .filter(d -> d.getEmployeeId().equals(employeeId))
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        EmployeeDocument archived = document.toBuilder()
                .isActive(false)
                .updatedAt(LocalDateTime.now())
                .build();

        documentRepository.save(archived);
        log.info("Document archived: id={}, archivedBy={}", documentId, archivedBy);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentCategory> listCategories() {
        return documentRepository.findAllCategories();
    }

    // ---- Helpers ----

    private void validateEmployee(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
    }

    private void validateFile(String fileName, String contentType, long fileSize) {
        if (fileSize > MAX_FILE_SIZE_BYTES) {
            throw new DocumentUploadException(
                    "Fichier trop volumineux : " + fileSize + " octets (max 10 Mo)");
        }
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new DocumentUploadException(
                    "Type de fichier non autorisé : " + contentType +
                    ". Types acceptés : PDF, DOCX, JPEG, PNG");
        }
        if (fileName == null || fileName.isBlank()) {
            throw new DocumentUploadException("Le nom du fichier est obligatoire");
        }
    }
}
