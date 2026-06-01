package com.menko.rh.domain.exception;

public final class DuplicateInterviewFeedbackException extends DomainException {
    public DuplicateInterviewFeedbackException(String interviewId) {
        super("DUPLICATE_INTERVIEW_FEEDBACK", "Un retour existe déjà pour cet entretien : " + interviewId);
    }
}
