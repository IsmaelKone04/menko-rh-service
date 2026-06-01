package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record UpdateShiftTypeRequest(
        @NotBlank String    name,
        @NotNull LocalTime  startTime,
        @NotNull LocalTime  endTime,
        @Min(0) int         breakDurationMinutes,
        String              color
) {}
