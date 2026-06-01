package com.menko.rh.domain.exception;

import java.util.UUID;

public final class DisciplinaryRecordNotFoundException extends DomainException {

    public DisciplinaryRecordNotFoundException(UUID id) {
        super("DISCIPLINARY_RECORD_NOT_FOUND", "Dossier disciplinaire introuvable : " + id);
    }
}
