package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PromoteEmployeeRequest(
        @NotNull(message = "Le nouveau poste est obligatoire")
        UUID newPositionId,

        UUID newDepartmentId
) {}
