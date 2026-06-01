package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTrainingPlanRequest(
        @Min(2000) @Max(2100) int year,
        @NotNull @DecimalMin("0") BigDecimal budget
) {}
