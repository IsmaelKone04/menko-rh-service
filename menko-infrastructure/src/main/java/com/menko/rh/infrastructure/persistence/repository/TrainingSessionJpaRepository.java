package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.infrastructure.persistence.entity.TrainingSessionJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TrainingSessionJpaRepository extends JpaRepository<TrainingSessionJpaEntity, UUID> {

    @Query("SELECT s FROM TrainingSessionJpaEntity s " +
           "WHERE s.id = :id " +
           "AND EXISTS (SELECT c FROM TrainingCatalogJpaEntity c WHERE c.id = s.catalogId AND c.filialeId = :filialeId)")
    Optional<TrainingSessionJpaEntity> findByIdAndCatalogFilialeId(
            @Param("id") UUID id,
            @Param("filialeId") UUID filialeId);

    @Query("SELECT s FROM TrainingSessionJpaEntity s " +
           "WHERE s.catalogId = :catalogId " +
           "AND (:status IS NULL OR s.status = :status) " +
           "ORDER BY s.startDate ASC")
    Page<TrainingSessionJpaEntity> findByCatalogId(
            @Param("catalogId") UUID catalogId,
            @Param("status") TrainingSessionStatus status,
            Pageable pageable);

    @Query("SELECT s FROM TrainingSessionJpaEntity s " +
           "WHERE EXISTS (SELECT c FROM TrainingCatalogJpaEntity c WHERE c.id = s.catalogId AND c.filialeId = :filialeId) " +
           "AND s.startDate >= :from " +
           "AND s.status = 'PLANNED' " +
           "ORDER BY s.startDate ASC")
    Page<TrainingSessionJpaEntity> findUpcomingByFilialeId(
            @Param("filialeId") UUID filialeId,
            @Param("from") LocalDate from,
            Pageable pageable);

    @Query("SELECT COUNT(e) FROM TrainingEnrollmentJpaEntity e WHERE e.sessionId = :sessionId AND e.status <> 'ABSENT'")
    int countActiveEnrollments(@Param("sessionId") UUID sessionId);
}
