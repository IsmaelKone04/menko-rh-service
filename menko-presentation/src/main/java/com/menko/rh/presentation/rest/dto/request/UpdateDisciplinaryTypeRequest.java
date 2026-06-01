package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDisciplinaryTypeRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 500) String description,
        @Min(0) int legalDelayDays
) {}
