package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.infrastructure.persistence.entity.CareerHistoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerHistoryJpaRepository extends JpaRepository<CareerHistoryJpaEntity, UUID> {

    List<CareerHistoryJpaEntity> findByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(UUID employeeId);

    List<CareerHistoryJpaEntity> findByEmployeeIdAndChangeType(UUID employeeId, CareerChangeType changeType);

    Optional<CareerHistoryJpaEntity> findTopByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(UUID employeeId);
}
