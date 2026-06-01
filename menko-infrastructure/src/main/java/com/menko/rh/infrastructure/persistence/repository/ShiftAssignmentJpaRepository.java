package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.ShiftAssignmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ShiftAssignmentJpaRepository extends JpaRepository<ShiftAssignmentJpaEntity, UUID> {
    List<ShiftAssignmentJpaEntity> findByScheduleId(UUID scheduleId);
    boolean existsByScheduleIdAndEmployeeIdAndDayDate(UUID scheduleId, UUID employeeId, LocalDate dayDate);
}
