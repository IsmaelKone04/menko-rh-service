package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePositionRequest(
        @NotNull(message = "Le département est obligatoire")
        UUID departmentId,

        @NotBlank(message = "L'intitulé du poste est obligatoire")
        @Size(max = 150)
        String title,

        @NotBlank(message = "Le code du poste est obligatoire")
        @Size(max = 20)
        @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Le code ne doit contenir que des lettres majuscules, chiffres, tirets et underscores")
        String code,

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
