package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSkillRequest(

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 150)
        String label,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Le statut actif est obligatoire")
        Boolean active
) {}
