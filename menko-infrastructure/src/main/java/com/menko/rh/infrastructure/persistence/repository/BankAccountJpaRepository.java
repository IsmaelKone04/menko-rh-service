package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.BankAccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountJpaRepository extends JpaRepository<BankAccountJpaEntity, UUID> {

    Optional<BankAccountJpaEntity> findByIdAndEmployeeId(UUID id, UUID employeeId);

    List<BankAccountJpaEntity> findByEmployeeId(UUID employeeId);

    List<BankAccountJpaEntity> findByEmployeeIdAndActive(UUID employeeId, boolean active);

    Optional<BankAccountJpaEntity> findByEmployeeIdAndPrimaryTrue(UUID employeeId);

    @Modifying
    @Query("UPDATE BankAccountJpaEntity b SET b.primary = false WHERE b.employeeId = :employeeId")
    void clearPrimaryForEmployee(@Param("employeeId") UUID employeeId);
}
