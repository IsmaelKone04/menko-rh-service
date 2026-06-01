package com.menko.rh.domain.exception;

import java.util.UUID;

public final class LeaveBalanceNotFoundException extends DomainException {

    public LeaveBalanceNotFoundException(UUID employeeId, UUID leaveTypeId, int year) {
        super("LEAVE_BALANCE_NOT_FOUND",
              "Solde de congé introuvable pour l'employé " + employeeId +
              ", type " + leaveTypeId + ", année " + year);
    }
}
