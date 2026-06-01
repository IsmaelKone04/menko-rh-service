package com.menko.rh.domain.exception;

import java.util.UUID;

public final class DisciplinaryAttachmentNotFoundException extends DomainException {

    public DisciplinaryAttachmentNotFoundException(UUID id) {
        super("DISCIPLINARY_ATTACHMENT_NOT_FOUND", "Pièce jointe disciplinaire introuvable : " + id);
    }
}
