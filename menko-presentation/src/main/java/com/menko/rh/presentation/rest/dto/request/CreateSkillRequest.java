package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSkillRequest(

        @NotNull(message = "La catégorie est obligatoire")
        UUID categoryId,

        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 50)
        @Pattern(regexp = "^[A-Z0-9_]+$", message = "Le code ne doit contenir que des lettres majuscules, chiffres et underscores")
        String code,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 150)
        String label,

        @Size(max = 1000)
        String description
) {}
