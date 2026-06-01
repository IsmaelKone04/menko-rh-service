package com.menko.rh.domain.exception;

import java.util.UUID;

public final class LeaveTypeNotFoundException extends DomainException {

    public LeaveTypeNotFoundException(UUID leaveTypeId) {
        super("LEAVE_TYPE_NOT_FOUND", "Type de congé introuvable : " + leaveTypeId);
    }

    public LeaveTypeNotFoundException(String code) {
        super("LEAVE_TYPE_NOT_FOUND", "Type de congé introuvable : " + code);
    }
}
