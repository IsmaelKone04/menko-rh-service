package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryRecordJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DisciplinaryRecordJpaRepository extends JpaRepository<DisciplinaryRecordJpaEntity, UUID> {

    Optional<DisciplinaryRecordJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("SELECT r FROM DisciplinaryRecordJpaEntity r " +
           "JOIN DisciplinaryTypeJpaEntity t ON t.id = r.typeId " +
           "WHERE r.filialeId = :filialeId " +
           "AND (:employeeId IS NULL OR r.employeeId = :employeeId) " +
           "AND (:sanctionCode IS NULL OR t.code = :sanctionCode) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:from IS NULL OR r.incidentDate >= :from) " +
           "AND (:to IS NULL OR r.incidentDate <= :to) " +
           "ORDER BY r.createdAt DESC")
    Page<DisciplinaryRecordJpaEntity> findByFiliale(
            @Param("filialeId") UUID filialeId,
            @Param("employeeId") UUID employeeId,
            @Param("sanctionCode") DisciplinarySanctionCode sanctionCode,
            @Param("status") DisciplinaryRecordStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("SELECT r FROM DisciplinaryRecordJpaEntity r " +
           "JOIN DisciplinaryTypeJpaEntity t ON t.id = r.typeId " +
           "WHERE r.employeeId = :employeeId AND r.filialeId = :filialeId " +
           "AND (:sanctionCode IS NULL OR t.code = :sanctionCode) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:from IS NULL OR r.incidentDate >= :from) " +
           "AND (:to IS NULL OR r.incidentDate <= :to) " +
           "ORDER BY r.createdAt DESC")
    Page<DisciplinaryRecordJpaEntity> findByEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("filialeId") UUID filialeId,
            @Param("sanctionCode") DisciplinarySanctionCode sanctionCode,
            @Param("status") DisciplinaryRecordStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);
}
