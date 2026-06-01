package com.menko.rh.domain.exception;

import java.util.UUID;

public final class OvertimeRequestNotFoundException extends DomainException {

    public OvertimeRequestNotFoundException(UUID overtimeRequestId) {
        super("OVERTIME_REQUEST_NOT_FOUND", "Demande d'heures supplémentaires introuvable : " + overtimeRequestId);
    }
}
