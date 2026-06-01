package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.infrastructure.persistence.entity.TrainingPlanJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TrainingPlanJpaRepository extends JpaRepository<TrainingPlanJpaEntity, UUID> {

    Optional<TrainingPlanJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    boolean existsByFilialeIdAndYear(UUID filialeId, int year);

    @Query("SELECT p FROM TrainingPlanJpaEntity p " +
           "WHERE p.filialeId = :filialeId " +
           "AND (:status IS NULL OR p.status = :status) " +
           "ORDER BY p.year DESC")
    Page<TrainingPlanJpaEntity> findByFilialeId(
            @Param("filialeId") UUID filialeId,
            @Param("status") TrainingPlanStatus status,
            Pageable pageable);
}
