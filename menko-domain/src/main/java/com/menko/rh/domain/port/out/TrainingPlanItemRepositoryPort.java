package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.TrainingPlanItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingPlanItemRepositoryPort {

    TrainingPlanItem save(TrainingPlanItem item);

    Optional<TrainingPlanItem> findById(UUID id);

    List<TrainingPlanItem> findByPlanId(UUID planId);

    void deleteById(UUID id);

    void deleteByPlanId(UUID planId);
}
