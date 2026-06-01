package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EnrollTrainingRequest(
        @NotNull UUID sessionId,
        @NotNull UUID employeeId
) {}
