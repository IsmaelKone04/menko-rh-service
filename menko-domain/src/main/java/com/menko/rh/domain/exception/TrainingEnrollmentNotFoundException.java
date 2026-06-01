package com.menko.rh.domain.exception;

import java.util.UUID;

public final class TrainingEnrollmentNotFoundException extends DomainException {

    public TrainingEnrollmentNotFoundException(UUID id) {
        super("TRAINING_ENROLLMENT_NOT_FOUND", "Inscription de formation introuvable : " + id);
    }
}
