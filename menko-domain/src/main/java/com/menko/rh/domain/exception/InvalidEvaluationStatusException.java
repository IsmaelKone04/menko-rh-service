package com.menko.rh.domain.exception;

public final class InvalidEvaluationStatusException extends DomainException {

    public InvalidEvaluationStatusException(String currentStatus, String targetStatus) {
        super("INVALID_EVALUATION_STATUS_TRANSITION",
                "Transition de statut invalide : " + currentStatus + " -> " + targetStatus);
    }
}
