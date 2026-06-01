package com.menko.rh.domain.exception;

import java.util.UUID;

public final class CertificationNotFoundException extends DomainException {

    public CertificationNotFoundException(UUID id) {
        super("CERTIFICATION_NOT_FOUND", "Certification introuvable : " + id);
    }
}
