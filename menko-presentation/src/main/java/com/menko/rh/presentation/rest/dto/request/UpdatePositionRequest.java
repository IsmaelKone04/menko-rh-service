package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdatePositionRequest(
        @NotBlank(message = "L'intitulé du poste est obligatoire")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        @Size(max = 2000)
        String responsibilities,

        @Size(max = 2000)
        String requiredQualifications,

        @Min(value = 1, message = "Le niveau doit être compris entre 1 et 10")
        @Max(value = 10, message = "Le niveau doit être compris entre 1 et 10")
        int level,

        @DecimalMin(value = "0.0", inclusive = false, message = "Le salaire minimum doit être positif")
        BigDecimal minSalary,

        @DecimalMin(value = "0.0", inclusive = false, message = "Le salaire maximum doit être positif")
        BigDecimal maxSalary
) {}
