package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.AccidentSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record DeclareWorkAccidentRequest(
        @NotNull UUID            employeeId,
        @NotNull LocalDate       accidentDate,
        LocalDate                declarationDate,
        @NotBlank String         description,
        @NotNull AccidentSeverity severity,
        int                      workStoppageDays,
        String                   witnessNames,
        String                   location
) {}
