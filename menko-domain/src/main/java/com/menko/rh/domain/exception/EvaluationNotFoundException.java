package com.menko.rh.domain.exception;

import java.util.UUID;

public final class EvaluationNotFoundException extends DomainException {

    public EvaluationNotFoundException(UUID id) {
        super("EVALUATION_NOT_FOUND", "Évaluation introuvable : " + id);
    }
}
