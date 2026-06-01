package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.LeaveBalanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveBalanceJpaRepository extends JpaRepository<LeaveBalanceJpaEntity, UUID> {

    Optional<LeaveBalanceJpaEntity> findByEmployeeIdAndLeaveTypeIdAndYear(
            UUID employeeId, UUID leaveTypeId, int year);

    List<LeaveBalanceJpaEntity> findByEmployeeIdAndYear(UUID employeeId, int year);

    List<LeaveBalanceJpaEntity> findByLeaveTypeIdAndYear(UUID leaveTypeId, int year);
}
