package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.AccidentSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateWorkAccidentRequest(
        @NotBlank String         description,
        @NotNull AccidentSeverity severity,
        int                      workStoppageDays,
        String                   witnessNames,
        String                   location
) {}
