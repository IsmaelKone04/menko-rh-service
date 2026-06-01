package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.EvaluationType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateEvaluationRequest(
        @NotNull UUID templateId,
        @NotNull UUID employeeId,
        @NotNull UUID evaluatorId,
        @NotNull EvaluationType type,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd
) {}
