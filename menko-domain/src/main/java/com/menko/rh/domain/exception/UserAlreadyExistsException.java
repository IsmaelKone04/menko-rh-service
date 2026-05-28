package com.menko.rh.domain.exception;

public final class UserAlreadyExistsException extends DomainException {

    public UserAlreadyExistsException(String email) {
        super("USER_ALREADY_EXISTS", "Un utilisateur avec l'email " + email + " existe déjà");
    }
}
