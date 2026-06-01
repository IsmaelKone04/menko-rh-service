package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class ShiftAssignment {
    private UUID      id;
    private UUID      scheduleId;
    private UUID      employeeId;
    private UUID      shiftTypeId;
    private LocalDate dayDate;
    private String    notes;
    private Instant   createdAt;
    private Instant   updatedAt;
}
