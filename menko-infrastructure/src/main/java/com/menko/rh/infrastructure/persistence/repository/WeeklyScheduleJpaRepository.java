package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.WeeklyScheduleJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.UUID;

public interface WeeklyScheduleJpaRepository extends JpaRepository<WeeklyScheduleJpaEntity, UUID> {
    boolean existsByFilialeIdAndDepartmentIdAndWeekStart(UUID filialeId, UUID departmentId, LocalDate weekStart);

    @Query("""
           SELECT s FROM WeeklyScheduleJpaEntity s
           WHERE s.filialeId = :filialeId
           AND (:departmentId IS NULL OR s.departmentId = :departmentId)
           AND (:weekStart IS NULL OR s.weekStart = :weekStart)
           ORDER BY s.weekStart DESC
           """)
    Page<WeeklyScheduleJpaEntity> findByFilter(UUID filialeId, UUID departmentId, LocalDate weekStart, Pageable pageable);
}
