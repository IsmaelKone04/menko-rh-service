package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record AddPlanItemRequest(
        @NotNull UUID catalogId,
        @Min(1) int plannedSessions,
        @NotNull @DecimalMin("0") BigDecimal allocatedBudget
) {}
