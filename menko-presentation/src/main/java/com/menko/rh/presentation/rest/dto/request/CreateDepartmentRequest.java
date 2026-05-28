package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateDepartmentRequest(
        UUID parentId,

        @NotBlank(message = "Le nom du département est obligatoire")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "Le code du département est obligatoire")
        @Size(max = 20)
        @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Le code ne doit contenir que des lettres majuscules, chiffres, tirets et underscores")
        String code,

        @Size(max = 500)
        String description
) {}
