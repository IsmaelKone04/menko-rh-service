package com.menko.rh.domain.exception;

public final class InvalidCandidateStatusException extends DomainException {
    public InvalidCandidateStatusException(String message) {
        super("INVALID_CANDIDATE_STATUS_TRANSITION", message);
    }
}
