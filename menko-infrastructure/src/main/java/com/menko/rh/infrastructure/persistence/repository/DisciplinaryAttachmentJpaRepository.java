package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.DisciplinaryAttachmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DisciplinaryAttachmentJpaRepository extends JpaRepository<DisciplinaryAttachmentJpaEntity, UUID> {

    List<DisciplinaryAttachmentJpaEntity> findByRecordId(UUID recordId);

    void deleteByRecordId(UUID recordId);
}
