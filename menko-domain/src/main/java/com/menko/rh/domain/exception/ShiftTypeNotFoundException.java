package com.menko.rh.domain.exception;

public final class ShiftTypeNotFoundException extends DomainException {
    public ShiftTypeNotFoundException(String id) {
        super("SHIFT_TYPE_NOT_FOUND", "Type de shift introuvable : " + id);
    }
}
