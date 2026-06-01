package com.menko.rh.domain.exception;

public final class MedicalVisitNotFoundException extends DomainException {
    public MedicalVisitNotFoundException(String id) {
        super("MEDICAL_VISIT_NOT_FOUND", "Visite médicale introuvable : " + id);
    }
}
