package com.menko.rh.domain.exception;

import java.util.UUID;

public final class TrainingCatalogNotFoundException extends DomainException {

    public TrainingCatalogNotFoundException(UUID id) {
        super("TRAINING_CATALOG_NOT_FOUND", "Catalogue de formation introuvable : " + id);
    }
}
