package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.EmployeeDocumentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EmployeeDocumentJpaRepository extends JpaRepository<EmployeeDocumentJpaEntity, UUID> {

    List<EmployeeDocumentJpaEntity> findByEmployeeId(UUID employeeId);

    List<EmployeeDocumentJpaEntity> findByEmployeeIdAndIsActive(UUID employeeId, boolean isActive);

    List<EmployeeDocumentJpaEntity> findByEmployeeIdAndCategoryId(UUID employeeId, UUID categoryId);

    List<EmployeeDocumentJpaEntity> findByEmployeeIdAndCategoryIdAndIsActive(
            UUID employeeId, UUID categoryId, boolean isActive);

    int countByEmployeeIdAndCategoryId(UUID employeeId, UUID categoryId);

    @Modifying
    @Query("UPDATE EmployeeDocumentJpaEntity d SET d.isActive = false " +
           "WHERE d.employeeId = :employeeId AND d.categoryId = :categoryId AND d.isActive = true")
    void deactivatePreviousVersions(@Param("employeeId") UUID employeeId,
                                    @Param("categoryId") UUID categoryId);
}
