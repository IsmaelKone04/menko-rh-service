package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.TimesheetStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder
public class TimesheetResponse {
    private final UUID            id;
    private final UUID            employeeId;
    private final UUID            filialeId;
    private final LocalDate       date;
    private final LocalDateTime   checkIn;
    private final LocalDateTime   checkOut;
    private final LocalTime       plannedCheckIn;
    private final LocalTime       plannedCheckOut;
    private final int             breakDurationMinutes;
    private final Integer         workedMinutes;
    private final int             lateMinutes;
    private final int             overtimeMinutes;
    private final TimesheetStatus status;
    private final UUID            leaveRequestId;
    private final String          notes;
    private final UUID            validatedBy;
    private final LocalDateTime   validatedAt;
    private final LocalDateTime   createdAt;
    private final LocalDateTime   updatedAt;
}
