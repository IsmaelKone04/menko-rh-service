package com.menko.rh.domain.exception;

public final class InternshipEvaluationNotFoundException extends DomainException {
    public InternshipEvaluationNotFoundException(String id) {
        super("INTERNSHIP_EVALUATION_NOT_FOUND", "Évaluation de stage introuvable : " + id);
    }
}
