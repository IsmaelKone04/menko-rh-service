package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateFilialeRequest(
        @NotBlank(message = "Le nom de la filiale est obligatoire")
        @Size(max = 100)
        String nom,

        String description
) {}
