package com.menko.rh.domain.exception;

public final class MfaException extends DomainException {

    public MfaException(String message) {
        super("MFA_ERROR", message);
    }
}
