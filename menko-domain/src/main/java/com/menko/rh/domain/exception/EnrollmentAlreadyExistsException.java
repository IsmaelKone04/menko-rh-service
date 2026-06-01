package com.menko.rh.domain.exception;

import java.util.UUID;

public final class EnrollmentAlreadyExistsException extends DomainException {

    public EnrollmentAlreadyExistsException(UUID employeeId, UUID sessionId) {
        super("ENROLLMENT_ALREADY_EXISTS",
                "L'employé " + employeeId + " est déjà inscrit à la session " + sessionId);
    }
}
