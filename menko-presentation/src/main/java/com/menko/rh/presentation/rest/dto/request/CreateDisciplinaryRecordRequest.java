package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateDisciplinaryRecordRequest(
        @NotNull UUID employeeId,
        @NotNull UUID typeId,
        @NotBlank @Size(max = 2000) String description,
        @NotNull LocalDate incidentDate
) {}
