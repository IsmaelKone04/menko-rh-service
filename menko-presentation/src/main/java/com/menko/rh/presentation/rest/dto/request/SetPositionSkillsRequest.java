package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SetPositionSkillsRequest(

        @NotEmpty(message = "La liste des compétences ne peut pas être vide")
        @Valid
        List<RequiredSkillItem> skills
) {
    public record RequiredSkillItem(

            @NotNull(message = "La compétence est obligatoire")
            UUID skillId,

            @NotNull(message = "Le niveau requis est obligatoire")
            @Min(value = 1, message = "Le niveau minimum est 1")
            @Max(value = 5, message = "Le niveau maximum est 5")
            Integer requiredLevel
    ) {}
}
