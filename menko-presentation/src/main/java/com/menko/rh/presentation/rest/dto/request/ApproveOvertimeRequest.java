package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ApproveOvertimeRequest(

        @NotNull(message = "Le nombre d'heures réelles est obligatoire")
        @DecimalMin(value = "0.5", message = "Minimum 0.5 heure")
        @DecimalMax(value = "24.0", message = "Maximum 24 heures")
        BigDecimal actualHours,

        @Size(max = 500)
        String comment
) {}
