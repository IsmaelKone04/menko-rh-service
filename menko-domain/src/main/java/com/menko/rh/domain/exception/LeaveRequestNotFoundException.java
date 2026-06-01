package com.menko.rh.domain.exception;

import java.util.UUID;

public final class LeaveRequestNotFoundException extends DomainException {

    public LeaveRequestNotFoundException(UUID leaveRequestId) {
        super("LEAVE_REQUEST_NOT_FOUND", "Demande de congé introuvable : " + leaveRequestId);
    }
}
