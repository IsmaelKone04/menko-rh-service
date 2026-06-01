package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.CertificationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CertificationJpaRepository extends JpaRepository<CertificationJpaEntity, UUID> {

    @Query("SELECT c FROM CertificationJpaEntity c " +
           "WHERE c.id = :id AND c.employeeId IN " +
           "(SELECT e.id FROM EmployeeJpaEntity e WHERE e.filialeId = :filialeId)")
    Optional<CertificationJpaEntity> findByIdAndEmployeeFilialeId(
            @Param("id") UUID id,
            @Param("filialeId") UUID filialeId);

    @Query("SELECT c FROM CertificationJpaEntity c " +
           "WHERE c.employeeId = :employeeId " +
           "AND c.employeeId IN (SELECT e.id FROM EmployeeJpaEntity e WHERE e.filialeId = :filialeId) " +
           "ORDER BY c.obtainedDate DESC")
    Page<CertificationJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            Pageable pageable);

    @Query("SELECT c FROM CertificationJpaEntity c " +
           "WHERE c.employeeId IN (SELECT e.id FROM EmployeeJpaEntity e WHERE e.filialeId = :filialeId) " +
           "AND c.expiryDate IS NOT NULL AND c.expiryDate < :before " +
           "ORDER BY c.expiryDate ASC")
    List<CertificationJpaEntity> findExpiringBefore(
            @Param("filialeId") UUID filialeId,
            @Param("before") LocalDate before);
}
