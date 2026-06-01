package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateHolidayRequest(

        UUID filialeId,

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100)
        String label,

        boolean recurring
) {}
