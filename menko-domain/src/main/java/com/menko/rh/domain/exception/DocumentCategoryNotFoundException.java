package com.menko.rh.domain.exception;

public final class DocumentCategoryNotFoundException extends DomainException {

    public DocumentCategoryNotFoundException(String identifier) {
        super("DOCUMENT_CATEGORY_NOT_FOUND", "Catégorie de document introuvable : " + identifier);
    }
}
