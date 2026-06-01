package com.menko.rh.domain.exception;

import java.util.UUID;

public final class TrainingPlanNotFoundException extends DomainException {

    public TrainingPlanNotFoundException(UUID id) {
        super("TRAINING_PLAN_NOT_FOUND", "Plan de formation introuvable : " + id);
    }
}
