package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.TrainingPlan;
import com.menko.rh.domain.model.TrainingPlanItem;
import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.util.UUID;

public interface TrainingPlanUseCase {

    record CreatePlanCommand(
            UUID filialeId,
            int year,
            BigDecimal budget,
            UUID createdBy
    ) {}

    record AddPlanItemCommand(
            UUID catalogId,
            int plannedSessions,
            BigDecimal allocatedBudget
    ) {}

    TrainingPlan createPlan(CreatePlanCommand command);

    TrainingPlan getById(UUID id, UUID filialeId);

    PagedResult<TrainingPlan> listByFiliale(UUID filialeId, TrainingPlanStatus status, int page, int size);

    TrainingPlanItem addItem(UUID planId, UUID filialeId, AddPlanItemCommand command);

    void removeItem(UUID planId, UUID itemId, UUID filialeId);

    TrainingPlan approvePlan(UUID id, UUID filialeId, UUID approvedBy);

    TrainingPlan closePlan(UUID id, UUID filialeId);
}
