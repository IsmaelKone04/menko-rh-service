package com.menko.rh.domain.exception;

public final class DepartmentNotFoundException extends DomainException {

    public DepartmentNotFoundException(String identifier) {
        super("DEPARTMENT_NOT_FOUND", "Département introuvable : " + identifier);
    }
}
