package com.menko.rh.domain.exception;

public final class FilialeNotFoundException extends DomainException {

    public FilialeNotFoundException(String identifier) {
        super("FILIALE_NOT_FOUND", "Filiale introuvable : " + identifier);
    }
}
