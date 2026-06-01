package com.menko.rh.domain.exception;

import java.util.UUID;

public final class TrainingSessionNotFoundException extends DomainException {

    public TrainingSessionNotFoundException(UUID id) {
        super("TRAINING_SESSION_NOT_FOUND", "Session de formation introuvable : " + id);
    }
}
