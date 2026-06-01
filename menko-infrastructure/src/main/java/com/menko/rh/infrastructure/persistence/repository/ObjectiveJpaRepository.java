package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.infrastructure.persistence.entity.ObjectiveJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ObjectiveJpaRepository extends JpaRepository<ObjectiveJpaEntity, UUID> {

    Optional<ObjectiveJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("SELECT o FROM ObjectiveJpaEntity o " +
           "WHERE o.employeeId = :employeeId AND o.filialeId = :filialeId " +
           "AND (:status IS NULL OR o.status = :status) " +
           "ORDER BY o.createdAt DESC")
    Page<ObjectiveJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") ObjectiveStatus status,
            Pageable pageable);
}
