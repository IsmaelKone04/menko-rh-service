package com.menko.rh.domain.exception;

public final class InvalidInternshipStatusException extends DomainException {
    public InvalidInternshipStatusException(String message) {
        super("INVALID_INTERNSHIP_STATUS_TRANSITION", message);
    }
}
