package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.ObjectiveProgressJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ObjectiveProgressJpaRepository extends JpaRepository<ObjectiveProgressJpaEntity, UUID> {

    List<ObjectiveProgressJpaEntity> findByObjectiveIdOrderByNotedAtDesc(UUID objectiveId);

    void deleteByObjectiveId(UUID objectiveId);
}
