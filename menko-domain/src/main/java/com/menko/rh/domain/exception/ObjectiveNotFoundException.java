package com.menko.rh.domain.exception;

import java.util.UUID;

public final class ObjectiveNotFoundException extends DomainException {

    public ObjectiveNotFoundException(UUID id) {
        super("OBJECTIVE_NOT_FOUND", "Objectif introuvable : " + id);
    }
}
