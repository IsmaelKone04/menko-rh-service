package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateFilialeRequest(
        @NotBlank(message = "Le code filiale est obligatoire")
        @Size(max = 10, message = "Le code ne peut dépasser 10 caractères")
        @Pattern(regexp = "^[A-Z0-9]+$", message = "Le code ne doit contenir que des lettres majuscules et chiffres")
        String code,

        @NotBlank(message = "Le nom de la filiale est obligatoire")
        @Size(max = 100)
        String nom,

        String description
) {}
