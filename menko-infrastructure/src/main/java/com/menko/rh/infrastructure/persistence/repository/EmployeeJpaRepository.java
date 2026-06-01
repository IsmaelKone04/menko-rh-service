package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.EmploymentStatus;
import com.menko.rh.infrastructure.persistence.entity.EmployeeJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeJpaEntity, UUID> {

    Optional<EmployeeJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<EmployeeJpaEntity> findByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumberAndFilialeId(String employeeNumber, UUID filialeId);

    Page<EmployeeJpaEntity> findByFilialeId(UUID filialeId, Pageable pageable);

    List<EmployeeJpaEntity> findByFilialeId(UUID filialeId, Sort sort);

    Page<EmployeeJpaEntity> findByFilialeIdAndDepartmentId(UUID filialeId, UUID departmentId, Pageable pageable);

    Page<EmployeeJpaEntity> findByFilialeIdAndEmploymentStatus(UUID filialeId, EmploymentStatus employmentStatus, Pageable pageable);

    Page<EmployeeJpaEntity> findByFilialeIdAndContractType(UUID filialeId, ContractType contractType, Pageable pageable);

    @Query("SELECT e FROM EmployeeJpaEntity e WHERE e.filialeId = :filialeId AND (" +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.employeeNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.professionalEmail) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<EmployeeJpaEntity> search(@Param("filialeId") UUID filialeId, @Param("query") String query, Pageable pageable);
}
