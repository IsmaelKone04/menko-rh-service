package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.TrainingPlanItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TrainingPlanItemJpaRepository extends JpaRepository<TrainingPlanItemJpaEntity, UUID> {

    List<TrainingPlanItemJpaEntity> findByPlanId(UUID planId);

    void deleteByPlanId(UUID planId);
}
