package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record AssignShiftRequest(
        @NotNull UUID      employeeId,
        @NotNull UUID      shiftTypeId,
        @NotNull LocalDate dayDate,
        String             notes
) {}
