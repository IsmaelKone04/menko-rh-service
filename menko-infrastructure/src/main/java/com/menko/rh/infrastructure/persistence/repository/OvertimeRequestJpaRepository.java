package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.infrastructure.persistence.entity.OvertimeRequestJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface OvertimeRequestJpaRepository extends JpaRepository<OvertimeRequestJpaEntity, UUID> {

    @Query("SELECT o FROM OvertimeRequestJpaEntity o " +
           "WHERE o.employeeId = :employeeId AND o.filialeId = :filialeId " +
           "AND (:status IS NULL OR o.status = :status) " +
           "ORDER BY o.date DESC")
    Page<OvertimeRequestJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("status") OvertimeStatus status,
            Pageable pageable);

    @Query("SELECT o FROM OvertimeRequestJpaEntity o " +
           "WHERE o.filialeId = :filialeId " +
           "AND (:status IS NULL OR o.status = :status) " +
           "ORDER BY o.date DESC")
    Page<OvertimeRequestJpaEntity> findByFiliale(
            @Param("filialeId") UUID filialeId,
            @Param("status") OvertimeStatus status,
            Pageable pageable);

    @Query("SELECT o FROM OvertimeRequestJpaEntity o " +
           "WHERE o.filialeId = :filialeId AND o.status = 'PENDING' " +
           "AND EXISTS (SELECT e FROM EmployeeJpaEntity e WHERE e.id = o.employeeId AND e.managerId = :managerId) " +
           "ORDER BY o.date ASC")
    Page<OvertimeRequestJpaEntity> findPendingForManager(
            @Param("managerId") UUID managerId,
            @Param("filialeId") UUID filialeId,
            Pageable pageable);
}
