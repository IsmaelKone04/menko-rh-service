package com.menko.rh.domain.exception;

public final class EmployeeNotFoundException extends DomainException {

    public EmployeeNotFoundException(String identifier) {
        super("EMPLOYEE_NOT_FOUND", "Employé introuvable : " + identifier);
    }
}
