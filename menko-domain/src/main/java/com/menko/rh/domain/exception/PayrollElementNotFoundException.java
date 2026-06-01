package com.menko.rh.domain.exception;

public final class PayrollElementNotFoundException extends DomainException {
    public PayrollElementNotFoundException(String id) {
        super("PAYROLL_ELEMENT_NOT_FOUND", "Élément de paie introuvable : " + id);
    }
}
