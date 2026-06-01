package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.DisciplinaryAttachment;
import com.menko.rh.domain.model.DisciplinaryRecord;
import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.port.out.DisciplinaryRecordRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryAttachmentJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryRecordJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.DisciplinaryAttachmentJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.DisciplinaryRecordJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DisciplinaryRecordRepositoryAdapter implements DisciplinaryRecordRepositoryPort {

    private final DisciplinaryRecordJpaRepository     recordRepository;
    private final DisciplinaryAttachmentJpaRepository attachmentRepository;

    @Override
    public DisciplinaryRecord save(DisciplinaryRecord record) {
        return toDomain(recordRepository.save(toEntity(record)));
    }

    @Override
    public Optional<DisciplinaryRecord> findById(UUID id) {
        return recordRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<DisciplinaryRecord> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return recordRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<DisciplinaryRecord> findByFiliale(UUID filialeId,
                                                          UUID employeeId,
                                                          DisciplinarySanctionCode sanctionCode,
                                                          DisciplinaryRecordStatus status,
                                                          LocalDate from, LocalDate to,
                                                          int page, int size) {
        Page<DisciplinaryRecordJpaEntity> result = recordRepository.findByFiliale(
                filialeId, employeeId, sanctionCode, status, from, to, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public PagedResult<DisciplinaryRecord> findByEmployee(UUID employeeId,
                                                           UUID filialeId,
                                                           DisciplinarySanctionCode sanctionCode,
                                                           DisciplinaryRecordStatus status,
                                                           LocalDate from, LocalDate to,
                                                           int page, int size) {
        Page<DisciplinaryRecordJpaEntity> result = recordRepository.findByEmployee(
                employeeId, filialeId, sanctionCode, status, from, to, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean existsById(UUID id) {
        return recordRepository.existsById(id);
    }

    private DisciplinaryRecord toDomain(DisciplinaryRecordJpaEntity e) {
        List<DisciplinaryAttachment> attachments = attachmentRepository.findByRecordId(e.getId())
                .stream().map(this::attachmentToDomain).toList();
        return DisciplinaryRecord.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .typeId(e.getTypeId())
                .description(e.getDescription())
                .incidentDate(e.getIncidentDate())
                .notificationDate(e.getNotificationDate())
                .status(e.getStatus())
                .createdBy(e.getCreatedBy())
                .rhValidatedBy(e.getRhValidatedBy())
                .rhValidatedAt(e.getRhValidatedAt())
                .directionValidatedBy(e.getDirectionValidatedBy())
                .directionValidatedAt(e.getDirectionValidatedAt())
                .attachments(attachments)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private DisciplinaryRecordJpaEntity toEntity(DisciplinaryRecord r) {
        return DisciplinaryRecordJpaEntity.builder()
                .id(r.getId())
                .employeeId(r.getEmployeeId())
                .filialeId(r.getFilialeId())
                .typeId(r.getTypeId())
                .description(r.getDescription())
                .incidentDate(r.getIncidentDate())
                .notificationDate(r.getNotificationDate())
                .status(r.getStatus())
                .createdBy(r.getCreatedBy())
                .rhValidatedBy(r.getRhValidatedBy())
                .rhValidatedAt(r.getRhValidatedAt())
                .directionValidatedBy(r.getDirectionValidatedBy())
                .directionValidatedAt(r.getDirectionValidatedAt())
                .build();
    }

    private DisciplinaryAttachment attachmentToDomain(DisciplinaryAttachmentJpaEntity e) {
        return DisciplinaryAttachment.builder()
                .id(e.getId())
                .recordId(e.getRecordId())
                .fileName(e.getFileName())
                .filePath(e.getFilePath())
                .fileSize(e.getFileSize())
                .fileType(e.getFileType())
                .uploadedBy(e.getUploadedBy())
                .uploadedAt(e.getUploadedAt())
                .build();
    }
}
