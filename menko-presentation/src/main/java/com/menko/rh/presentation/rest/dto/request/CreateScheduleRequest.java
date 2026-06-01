package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateScheduleRequest(
        @NotNull UUID      departmentId,
        @NotNull LocalDate weekStart
) {}
