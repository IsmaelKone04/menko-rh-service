package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.EmergencyContactJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyContactJpaRepository extends JpaRepository<EmergencyContactJpaEntity, UUID> {

    Optional<EmergencyContactJpaEntity> findByIdAndEmployeeId(UUID id, UUID employeeId);

    List<EmergencyContactJpaEntity> findByEmployeeId(UUID employeeId);

    Optional<EmergencyContactJpaEntity> findByEmployeeIdAndPrimaryTrue(UUID employeeId);

    @Modifying
    @Query("UPDATE EmergencyContactJpaEntity e SET e.primary = false WHERE e.employeeId = :employeeId")
    void clearPrimaryForEmployee(@Param("employeeId") UUID employeeId);
}
