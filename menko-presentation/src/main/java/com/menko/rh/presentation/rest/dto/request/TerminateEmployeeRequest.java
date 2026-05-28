package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.presentation.rest.validation.ValidTerminationChangeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TerminateEmployeeRequest(
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate terminationDate,

        @NotBlank(message = "La raison est obligatoire")
        @Size(max = 500)
        String terminationReason,

        @NotNull(message = "Le type de fin de contrat est obligatoire")
        @ValidTerminationChangeType
        CareerChangeType changeType
) {}
