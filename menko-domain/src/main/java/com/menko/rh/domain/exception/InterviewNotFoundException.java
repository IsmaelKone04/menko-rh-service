package com.menko.rh.domain.exception;

public final class InterviewNotFoundException extends DomainException {
    public InterviewNotFoundException(String id) {
        super("INTERVIEW_NOT_FOUND", "Entretien introuvable : " + id);
    }
}
