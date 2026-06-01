package com.menko.rh.domain.exception;

public final class WorkAccidentNotFoundException extends DomainException {
    public WorkAccidentNotFoundException(String id) {
        super("WORK_ACCIDENT_NOT_FOUND", "Accident de travail introuvable : " + id);
    }
}
