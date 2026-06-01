package com.menko.rh.domain.exception;

import java.time.LocalDate;
import java.util.UUID;

public final class TimesheetNotFoundException extends DomainException {

    public TimesheetNotFoundException(UUID timesheetId) {
        super("TIMESHEET_NOT_FOUND", "Pointage introuvable : " + timesheetId);
    }

    public TimesheetNotFoundException(UUID employeeId, LocalDate date) {
        super("TIMESHEET_NOT_FOUND", "Pointage introuvable pour l'employé " + employeeId + " le " + date);
    }
}
