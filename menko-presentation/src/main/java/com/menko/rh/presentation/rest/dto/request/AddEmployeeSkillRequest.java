package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddEmployeeSkillRequest(

        @NotNull(message = "La compétence est obligatoire")
        UUID skillId,

        @NotNull(message = "Le niveau est obligatoire")
        @Min(value = 1, message = "Le niveau minimum est 1 (débutant)")
        @Max(value = 5, message = "Le niveau maximum est 5 (expert)")
        Integer currentLevel,

        @Size(max = 1000)
        String notes
) {}
