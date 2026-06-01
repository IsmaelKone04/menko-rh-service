package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateSafetySheetRequest(
        @NotBlank String title,
        String           risks,
        String           protectiveEquipment,
        String           emergencyProcedures,
        String           specificInstructions
) {}
