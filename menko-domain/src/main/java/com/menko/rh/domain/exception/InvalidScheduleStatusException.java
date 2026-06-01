package com.menko.rh.domain.exception;

public final class InvalidScheduleStatusException extends DomainException {
    public InvalidScheduleStatusException(String message) {
        super("INVALID_SCHEDULE_STATUS_TRANSITION", message);
    }
}
