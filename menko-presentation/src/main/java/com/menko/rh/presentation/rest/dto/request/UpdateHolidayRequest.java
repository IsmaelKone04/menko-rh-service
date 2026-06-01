package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateHolidayRequest(

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100)
        String label,

        boolean recurring,

        boolean active
) {}
