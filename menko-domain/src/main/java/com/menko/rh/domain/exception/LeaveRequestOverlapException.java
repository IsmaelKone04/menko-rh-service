package com.menko.rh.domain.exception;

import java.time.LocalDate;

public final class LeaveRequestOverlapException extends DomainException {

    public LeaveRequestOverlapException(LocalDate startDate, LocalDate endDate) {
        super("LEAVE_REQUEST_OVERLAP",
              "Une demande de congé existe déjà sur la période du " +
              startDate + " au " + endDate);
    }
}
