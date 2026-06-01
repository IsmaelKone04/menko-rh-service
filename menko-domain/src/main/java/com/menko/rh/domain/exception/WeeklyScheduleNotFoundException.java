package com.menko.rh.domain.exception;

public final class WeeklyScheduleNotFoundException extends DomainException {
    public WeeklyScheduleNotFoundException(String id) {
        super("WEEKLY_SCHEDULE_NOT_FOUND", "Planning hebdomadaire introuvable : " + id);
    }
}
