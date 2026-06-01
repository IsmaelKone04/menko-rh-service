package com.menko.rh.domain.exception;

public final class InternshipNotFoundException extends DomainException {
    public InternshipNotFoundException(String id) {
        super("INTERNSHIP_NOT_FOUND", "Convention de stage introuvable : " + id);
    }
}
