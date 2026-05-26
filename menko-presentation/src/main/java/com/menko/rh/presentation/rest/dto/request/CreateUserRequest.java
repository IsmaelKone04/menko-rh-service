package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateUserRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String lastName,

        @Size(max = 20)
        String phoneNumber,

        UUID filialeId,

        UUID roleId,

        UUID roleFiliale
) {}
