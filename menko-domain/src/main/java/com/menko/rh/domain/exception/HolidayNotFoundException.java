package com.menko.rh.domain.exception;

import java.util.UUID;

public final class HolidayNotFoundException extends DomainException {

    public HolidayNotFoundException(UUID holidayId) {
        super("HOLIDAY_NOT_FOUND", "Jour férié introuvable : " + holidayId);
    }
}
