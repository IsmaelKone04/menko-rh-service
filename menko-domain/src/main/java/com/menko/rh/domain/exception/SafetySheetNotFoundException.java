package com.menko.rh.domain.exception;

public final class SafetySheetNotFoundException extends DomainException {
    public SafetySheetNotFoundException(String id) {
        super("SAFETY_SHEET_NOT_FOUND", "Fiche de sécurité introuvable : " + id);
    }
}
