package com.menko.rh.domain.exception;

import java.util.UUID;

public final class EvaluationAlreadyCompletedException extends DomainException {

    public EvaluationAlreadyCompletedException(UUID id) {
        super("EVALUATION_ALREADY_COMPLETED", "L'évaluation est déjà terminée : " + id);
    }
}
