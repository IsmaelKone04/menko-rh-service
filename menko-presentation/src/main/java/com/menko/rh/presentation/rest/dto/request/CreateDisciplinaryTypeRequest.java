package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDisciplinaryTypeRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull DisciplinarySanctionCode code,
        @Size(max = 500) String description,
        @Min(0) int legalDelayDays
) {}
