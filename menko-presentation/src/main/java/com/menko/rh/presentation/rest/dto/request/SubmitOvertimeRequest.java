package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SubmitOvertimeRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @NotNull(message = "Le nombre d'heures prévues est obligatoire")
        @DecimalMin(value = "0.5", message = "Minimum 0.5 heure")
        @DecimalMax(value = "24.0", message = "Maximum 24 heures par jour")
        BigDecimal plannedHours,

        @NotBlank(message = "Le motif est obligatoire")
        @Size(max = 1000)
        String reason
) {}
