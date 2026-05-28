package com.menko.rh.domain.exception;

public final class AuthenticationFailedException extends DomainException {

    public AuthenticationFailedException() {
        super("AUTHENTICATION_FAILED", "Email ou mot de passe incorrect");
    }
}
