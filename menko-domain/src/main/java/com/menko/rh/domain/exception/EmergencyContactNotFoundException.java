package com.menko.rh.domain.exception;

public final class EmergencyContactNotFoundException extends DomainException {

    public EmergencyContactNotFoundException(String identifier) {
        super("EMERGENCY_CONTACT_NOT_FOUND", "Contact d'urgence introuvable : " + identifier);
    }
}
