package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditLeaveBalanceRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "Le type de congé est obligatoire")
        UUID leaveTypeId,

        @NotNull(message = "L'année est obligatoire")
        @Min(2020) @Max(2100)
        Integer year,

        @NotNull(message = "Le nombre de jours est obligatoire")
        @DecimalMin(value = "0.5", message = "Le nombre de jours doit être positif")
        @DecimalMax(value = "365.0")
        BigDecimal days
) {}
