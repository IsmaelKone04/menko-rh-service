package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.AccidentSeverity;
import com.menko.rh.domain.model.WorkAccidentStatus;
import com.menko.rh.infrastructure.persistence.entity.WorkAccidentJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface WorkAccidentJpaRepository extends JpaRepository<WorkAccidentJpaEntity, UUID> {
    List<WorkAccidentJpaEntity> findByEmployeeIdAndFilialeId(UUID employeeId, UUID filialeId);

    @Query("""
           SELECT a FROM WorkAccidentJpaEntity a
           WHERE a.filialeId = :filialeId
           AND (:employeeId IS NULL OR a.employeeId = :employeeId)
           AND (:severity IS NULL OR a.severity = :severity)
           AND (:status IS NULL OR a.status = :status)
           """)
    Page<WorkAccidentJpaEntity> findByFilter(
            UUID filialeId, UUID employeeId,
            AccidentSeverity severity, WorkAccidentStatus status,
            Pageable pageable);
}
