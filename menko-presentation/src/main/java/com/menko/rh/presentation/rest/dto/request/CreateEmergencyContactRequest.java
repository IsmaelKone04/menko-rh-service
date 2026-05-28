package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEmergencyContactRequest(
        @NotBlank(message = "Le nom du contact est obligatoire")
        @Size(max = 150)
        String name,

        @NotBlank(message = "La relation est obligatoire")
        @Size(max = 100)
        String relationship,

        @NotBlank(message = "Le téléphone principal est obligatoire")
        @Size(max = 20)
        String phonePrimary,

        @Size(max = 20)
        String phoneSecondary,

        @Email(message = "Format email invalide")
        @Size(max = 150)
        String email,

        boolean primary
) {}
