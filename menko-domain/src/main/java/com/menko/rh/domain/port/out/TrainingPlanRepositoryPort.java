package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.TrainingPlan;
import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface TrainingPlanRepositoryPort {

    TrainingPlan save(TrainingPlan plan);

    Optional<TrainingPlan> findById(UUID id);

    Optional<TrainingPlan> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<TrainingPlan> findByFilialeId(UUID filialeId, TrainingPlanStatus status, int page, int size);

    boolean existsByFilialeIdAndYear(UUID filialeId, int year);

    boolean existsById(UUID id);
}
