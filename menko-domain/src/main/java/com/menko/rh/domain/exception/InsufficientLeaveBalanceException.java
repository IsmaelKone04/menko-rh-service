package com.menko.rh.domain.exception;

import java.math.BigDecimal;

public final class InsufficientLeaveBalanceException extends DomainException {

    public InsufficientLeaveBalanceException(BigDecimal requested, BigDecimal available) {
        super("INSUFFICIENT_LEAVE_BALANCE",
              "Solde de congé insuffisant : " + requested + " jours demandés, " +
              available + " disponibles");
    }
}
