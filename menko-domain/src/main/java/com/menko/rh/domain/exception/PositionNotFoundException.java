package com.menko.rh.domain.exception;

public final class PositionNotFoundException extends DomainException {

    public PositionNotFoundException(String identifier) {
        super("POSITION_NOT_FOUND", "Poste introuvable : " + identifier);
    }
}
