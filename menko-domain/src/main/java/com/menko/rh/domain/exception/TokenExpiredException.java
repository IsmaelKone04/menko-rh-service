package com.menko.rh.domain.exception;

public final class TokenExpiredException extends DomainException {

    public TokenExpiredException() {
        super("TOKEN_EXPIRED", "Le token a expiré");
    }
}
