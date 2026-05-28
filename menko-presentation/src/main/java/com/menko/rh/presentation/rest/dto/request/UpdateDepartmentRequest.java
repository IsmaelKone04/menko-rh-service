package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDepartmentRequest(
        @NotBlank(message = "Le nom du département est obligatoire")
        @Size(max = 100)
        String nom,

        @Size(max = 500)
        String description
) {}
