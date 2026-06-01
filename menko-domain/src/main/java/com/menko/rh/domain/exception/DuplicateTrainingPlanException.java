package com.menko.rh.domain.exception;

import java.util.UUID;

public final class DuplicateTrainingPlanException extends DomainException {

    public DuplicateTrainingPlanException(UUID filialeId, int year) {
        super("DUPLICATE_TRAINING_PLAN",
                "Un plan de formation existe déjà pour la filiale " + filialeId + " en " + year);
    }
}
