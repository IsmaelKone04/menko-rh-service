package com.menko.rh.domain.exception;

public final class DuplicateShiftAssignmentException extends DomainException {
    public DuplicateShiftAssignmentException(String employeeId, String date) {
        super("DUPLICATE_SHIFT_ASSIGNMENT", "L'employé " + employeeId + " a déjà un shift le " + date);
    }
}
