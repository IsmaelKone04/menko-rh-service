package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.infrastructure.persistence.entity.LeaveRequestJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.UUID;

public interface LeaveRequestJpaRepository extends JpaRepository<LeaveRequestJpaEntity, UUID> {

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN TRUE ELSE FALSE END FROM LeaveRequestJpaEntity r " +
           "WHERE r.employeeId = :employeeId " +
           "AND r.status NOT IN ('REJECTED', 'CANCELLED') " +
           "AND r.startDate <= :endDate AND r.endDate >= :startDate " +
           "AND (:excludeId IS NULL OR r.id <> :excludeId)")
    boolean existsOverlap(@Param("employeeId") UUID employeeId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate,
                          @Param("excludeId") UUID excludeId);

    @Query("SELECT r FROM LeaveRequestJpaEntity r " +
           "WHERE r.employeeId = :employeeId AND r.filialeId = :filialeId " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:dateFrom IS NULL OR r.startDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR r.endDate <= :dateTo) " +
           "ORDER BY r.createdAt DESC")
    Page<LeaveRequestJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") LeaveRequestStatus status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            Pageable pageable);

    @Query("SELECT r FROM LeaveRequestJpaEntity r " +
           "WHERE r.filialeId = :filialeId " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:dateFrom IS NULL OR r.startDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR r.endDate <= :dateTo) " +
           "ORDER BY r.createdAt DESC")
    Page<LeaveRequestJpaEntity> findByFiliale(
            @Param("filialeId") UUID filialeId,
            @Param("status") LeaveRequestStatus status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            Pageable pageable);

    @Query("SELECT r FROM LeaveRequestJpaEntity r " +
           "WHERE r.filialeId = :filialeId " +
           "AND r.status = 'PENDING' " +
           "AND EXISTS (SELECT e FROM EmployeeJpaEntity e WHERE e.id = r.employeeId AND e.managerId = :managerId) " +
           "ORDER BY r.createdAt ASC")
    Page<LeaveRequestJpaEntity> findPendingForManager(
            @Param("managerId") UUID managerId,
            @Param("filialeId") UUID filialeId,
            Pageable pageable);
}
