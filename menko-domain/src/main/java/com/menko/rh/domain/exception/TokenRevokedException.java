package com.menko.rh.domain.exception;

public final class TokenRevokedException extends DomainException {

    public TokenRevokedException() {
        super("TOKEN_REVOKED", "Ce token a été révoqué");
    }
}
