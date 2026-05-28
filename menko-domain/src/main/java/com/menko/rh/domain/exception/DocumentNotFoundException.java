package com.menko.rh.domain.exception;

import java.util.UUID;

public final class DocumentNotFoundException extends DomainException {

    public DocumentNotFoundException(UUID documentId) {
        super("DOCUMENT_NOT_FOUND", "Document introuvable : " + documentId);
    }
}
