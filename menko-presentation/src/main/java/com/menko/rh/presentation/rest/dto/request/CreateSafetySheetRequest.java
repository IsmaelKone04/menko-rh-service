package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateSafetySheetRequest(
        @NotNull UUID   positionId,
        @NotBlank String title,
        String           risks,
        String           protectiveEquipment,
        String           emergencyProcedures,
        String           specificInstructions
) {}
