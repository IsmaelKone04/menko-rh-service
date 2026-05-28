package com.menko.rh.domain.exception;

public final class InvalidPasswordResetTokenException extends DomainException {

    public InvalidPasswordResetTokenException() {
        super("INVALID_RESET_TOKEN", "Ce lien de réinitialisation est invalide ou a expiré");
    }
}
