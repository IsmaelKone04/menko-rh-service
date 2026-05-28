package com.menko.rh.domain.exception;

public final class UserNotFoundException extends DomainException {

    public UserNotFoundException(String identifier) {
        super("USER_NOT_FOUND", "Utilisateur introuvable : " + identifier);
    }
}
