package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.DisciplinaryAttachment;
import com.menko.rh.domain.port.out.DisciplinaryAttachmentRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryAttachmentJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.DisciplinaryAttachmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DisciplinaryAttachmentRepositoryAdapter implements DisciplinaryAttachmentRepositoryPort {

    private final DisciplinaryAttachmentJpaRepository jpaRepository;

    @Override
    public DisciplinaryAttachment save(DisciplinaryAttachment attachment) {
        return toDomain(jpaRepository.save(toEntity(attachment)));
    }

    @Override
    public Optional<DisciplinaryAttachment> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<DisciplinaryAttachment> findByRecordId(UUID recordId) {
        return jpaRepository.findByRecordId(recordId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByRecordId(UUID recordId) {
        jpaRepository.deleteByRecordId(recordId);
    }

    private DisciplinaryAttachment toDomain(DisciplinaryAttachmentJpaEntity e) {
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

    private DisciplinaryAttachmentJpaEntity toEntity(DisciplinaryAttachment a) {
        return DisciplinaryAttachmentJpaEntity.builder()
                .id(a.getId())
                .recordId(a.getRecordId())
                .fileName(a.getFileName())
                .filePath(a.getFilePath())
                .fileSize(a.getFileSize())
                .fileType(a.getFileType())
                .uploadedBy(a.getUploadedBy())
                .uploadedAt(a.getUploadedAt())
                .build();
    }
}
