package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.infrastructure.persistence.entity.TimesheetJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TimesheetJpaRepository extends JpaRepository<TimesheetJpaEntity, UUID> {

    Optional<TimesheetJpaEntity> findByEmployeeIdAndDate(UUID employeeId, LocalDate date);

    @Query("SELECT t FROM TimesheetJpaEntity t " +
           "WHERE t.employeeId = :employeeId AND t.filialeId = :filialeId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:dateFrom IS NULL OR t.date >= :dateFrom) " +
           "AND (:dateTo IS NULL OR t.date <= :dateTo) " +
           "ORDER BY t.date DESC")
    Page<TimesheetJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") TimesheetStatus status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            Pageable pageable);

    @Query("SELECT t FROM TimesheetJpaEntity t " +
           "WHERE t.filialeId = :filialeId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:dateFrom IS NULL OR t.date >= :dateFrom) " +
           "AND (:dateTo IS NULL OR t.date <= :dateTo) " +
           "ORDER BY t.date DESC")
    Page<TimesheetJpaEntity> findByFiliale(
            @Param("filialeId") UUID filialeId,
            @Param("status") TimesheetStatus status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            Pageable pageable);
}
