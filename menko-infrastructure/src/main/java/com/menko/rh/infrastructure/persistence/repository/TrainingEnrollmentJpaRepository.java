package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.infrastructure.persistence.entity.TrainingEnrollmentJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TrainingEnrollmentJpaRepository extends JpaRepository<TrainingEnrollmentJpaEntity, UUID> {

    Optional<TrainingEnrollmentJpaEntity> findBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId);

    boolean existsBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId);

    @Query("SELECT e FROM TrainingEnrollmentJpaEntity e " +
           "WHERE e.employeeId = :employeeId " +
           "AND EXISTS (SELECT s FROM TrainingSessionJpaEntity s " +
           "   WHERE s.id = e.sessionId " +
           "   AND EXISTS (SELECT c FROM TrainingCatalogJpaEntity c WHERE c.id = s.catalogId AND c.filialeId = :filialeId)) " +
           "AND (:status IS NULL OR e.status = :status) " +
           "ORDER BY e.createdAt DESC")
    Page<TrainingEnrollmentJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") EnrollmentStatus status,
            Pageable pageable);

    Page<TrainingEnrollmentJpaEntity> findBySessionIdOrderByCreatedAtAsc(UUID sessionId, Pageable pageable);
}
