package com.menko.rh.domain.exception;

import java.util.UUID;

public final class TrainingSessionFullException extends DomainException {

    public TrainingSessionFullException(UUID sessionId) {
        super("TRAINING_SESSION_FULL", "La session de formation est complète : " + sessionId);
    }
}
