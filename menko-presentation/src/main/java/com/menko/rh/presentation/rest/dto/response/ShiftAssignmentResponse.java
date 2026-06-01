package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class ShiftAssignmentResponse {
    private UUID      id;
    private UUID      scheduleId;
    private UUID      employeeId;
    private UUID      shiftTypeId;
    private LocalDate dayDate;
    private String    notes;
    private Instant   createdAt;
    private Instant   updatedAt;
}
