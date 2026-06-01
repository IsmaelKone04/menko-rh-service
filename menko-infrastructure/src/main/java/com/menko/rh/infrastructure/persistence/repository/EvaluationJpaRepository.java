package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.infrastructure.persistence.entity.EvaluationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationJpaRepository extends JpaRepository<EvaluationJpaEntity, UUID> {

    @Query("SELECT e FROM EvaluationJpaEntity e " +
           "WHERE e.evaluatorId = :evaluatorId AND e.filialeId = :filialeId " +
           "AND e.status = com.menko.rh.domain.model.EvaluationStatus.MANAGER_REVIEW " +
           "ORDER BY e.createdAt ASC")
    Page<EvaluationJpaEntity> findPendingForEvaluator(
            @Param("evaluatorId") UUID evaluatorId,
            @Param("filialeId") UUID filialeId,
            Pageable pageable);

    Optional<EvaluationJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("SELECT e FROM EvaluationJpaEntity e " +
           "WHERE e.filialeId = :filialeId " +
           "AND (:employeeId IS NULL OR e.employeeId = :employeeId) " +
           "AND (:status IS NULL OR e.status = :status) " +
           "AND (:type IS NULL OR e.type = :type) " +
           "AND (:periodStart IS NULL OR e.periodStart >= :periodStart) " +
           "AND (:periodEnd IS NULL OR e.periodEnd <= :periodEnd) " +
           "ORDER BY e.createdAt DESC")
    Page<EvaluationJpaEntity> findByFiliale(
            @Param("filialeId") UUID filialeId,
            @Param("employeeId") UUID employeeId,
            @Param("status") EvaluationStatus status,
            @Param("type") EvaluationType type,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd,
            Pageable pageable);

    @Query("SELECT e FROM EvaluationJpaEntity e " +
           "WHERE e.employeeId = :employeeId AND e.filialeId = :filialeId " +
           "AND (:status IS NULL OR e.status = :status) " +
           "ORDER BY e.createdAt DESC")
    Page<EvaluationJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") EvaluationStatus status,
            Pageable pageable);
}
