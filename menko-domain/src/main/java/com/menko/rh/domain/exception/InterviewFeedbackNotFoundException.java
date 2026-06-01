package com.menko.rh.domain.exception;

public final class InterviewFeedbackNotFoundException extends DomainException {
    public InterviewFeedbackNotFoundException(String id) {
        super("INTERVIEW_FEEDBACK_NOT_FOUND", "Retour d'entretien introuvable : " + id);
    }
}
