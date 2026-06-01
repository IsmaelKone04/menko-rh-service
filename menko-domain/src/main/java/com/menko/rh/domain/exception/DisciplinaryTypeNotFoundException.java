package com.menko.rh.domain.exception;

import java.util.UUID;

public final class DisciplinaryTypeNotFoundException extends DomainException {

    public DisciplinaryTypeNotFoundException(UUID id) {
        super("DISCIPLINARY_TYPE_NOT_FOUND", "Type disciplinaire introuvable : " + id);
    }
}
