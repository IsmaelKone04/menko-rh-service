package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.DocumentCategory;
import com.menko.rh.domain.model.EmployeeDocument;
import com.menko.rh.domain.port.out.DocumentRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.DocumentCategoryJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.EmployeeDocumentJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.DocumentCategoryJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.EmployeeDocumentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DocumentRepositoryAdapter implements DocumentRepositoryPort {

    private final EmployeeDocumentJpaRepository documentJpaRepository;
    private final DocumentCategoryJpaRepository categoryJpaRepository;

    @Override
    public EmployeeDocument save(EmployeeDocument document) {
        return toDomain(documentJpaRepository.save(toEntity(document)));
    }

    @Override
    public Optional<EmployeeDocument> findById(UUID id) {
        return documentJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<EmployeeDocument> findByEmployee(UUID employeeId, boolean activeOnly) {
        if (activeOnly) {
            return documentJpaRepository.findByEmployeeIdAndIsActive(employeeId, true)
                    .stream().map(this::toDomain).toList();
        }
        return documentJpaRepository.findByEmployeeId(employeeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<EmployeeDocument> findByEmployeeAndCategory(UUID employeeId, UUID categoryId, boolean activeOnly) {
        if (activeOnly) {
            return documentJpaRepository
                    .findByEmployeeIdAndCategoryIdAndIsActive(employeeId, categoryId, true)
                    .stream().map(this::toDomain).toList();
        }
        return documentJpaRepository.findByEmployeeIdAndCategoryId(employeeId, categoryId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deactivatePreviousVersions(UUID employeeId, UUID categoryId) {
        documentJpaRepository.deactivatePreviousVersions(employeeId, categoryId);
    }

    @Override
    public int countVersions(UUID employeeId, UUID categoryId) {
        return documentJpaRepository.countByEmployeeIdAndCategoryId(employeeId, categoryId);
    }

    @Override
    public List<DocumentCategory> findAllCategories() {
        return categoryJpaRepository.findByActiveTrue()
                .stream().map(this::toCategoryDomain).toList();
    }

    @Override
    public Optional<DocumentCategory> findCategoryById(UUID id) {
        return categoryJpaRepository.findById(id).map(this::toCategoryDomain);
    }

    @Override
    public Optional<DocumentCategory> findCategoryByCode(String code) {
        return categoryJpaRepository.findByCode(code).map(this::toCategoryDomain);
    }

    // ---- Mappers ----

    private EmployeeDocument toDomain(EmployeeDocumentJpaEntity e) {
        return EmployeeDocument.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .categoryId(e.getCategoryId())
                .fileName(e.getFileName())
                .filePath(e.getFilePath())
                .contentType(e.getContentType())
                .fileSize(e.getFileSize())
                .version(e.getVersion())
                .isActive(e.isActive())
                .description(e.getDescription())
                .uploadedBy(e.getUploadedBy())
                .uploadedAt(e.getUploadedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private EmployeeDocumentJpaEntity toEntity(EmployeeDocument d) {
        return EmployeeDocumentJpaEntity.builder()
                .id(d.getId())
                .employeeId(d.getEmployeeId())
                .categoryId(d.getCategoryId())
                .fileName(d.getFileName())
                .filePath(d.getFilePath())
                .contentType(d.getContentType())
                .fileSize(d.getFileSize())
                .version(d.getVersion())
                .isActive(d.isActive())
                .description(d.getDescription())
                .uploadedBy(d.getUploadedBy())
                .uploadedAt(d.getUploadedAt())
                .build();
    }

    private DocumentCategory toCategoryDomain(DocumentCategoryJpaEntity e) {
        return DocumentCategory.builder()
                .id(e.getId())
                .code(e.getCode())
                .label(e.getLabel())
                .description(e.getDescription())
                .requiresSensitiveRole(e.isRequiresSensitiveRole())
                .active(e.isActive())
                .build();
    }
}
