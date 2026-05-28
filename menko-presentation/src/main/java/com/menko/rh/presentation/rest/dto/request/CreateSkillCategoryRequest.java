package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.SkillType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateSkillCategoryRequest(

        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 50)
        @Pattern(regexp = "^[A-Z0-9_]+$", message = "Le code ne doit contenir que des lettres majuscules, chiffres et underscores")
        String code,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100)
        String label,

        @NotNull(message = "Le type est obligatoire")
        SkillType type,

        @Size(max = 500)
        String description
) {}
