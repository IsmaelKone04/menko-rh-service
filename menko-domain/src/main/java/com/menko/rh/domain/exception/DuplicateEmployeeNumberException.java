package com.menko.rh.domain.exception;

public final class DuplicateEmployeeNumberException extends DomainException {

    public DuplicateEmployeeNumberException(String employeeNumber) {
        super("DUPLICATE_EMPLOYEE_NUMBER", "Le matricule est déjà utilisé dans cette filiale : " + employeeNumber);
    }
}
