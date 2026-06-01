package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.SafetySheetJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SafetySheetJpaRepository extends JpaRepository<SafetySheetJpaEntity, UUID> {
    @Query("SELECT s FROM SafetySheetJpaEntity s WHERE s.filialeId = :filialeId AND (:positionId IS NULL OR s.positionId = :positionId)")
    List<SafetySheetJpaEntity> findByFilialeAndPosition(UUID filialeId, UUID positionId);
}
