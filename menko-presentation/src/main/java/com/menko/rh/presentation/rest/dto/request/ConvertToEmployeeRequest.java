package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ConvertToEmployeeRequest(
        @NotNull UUID employeeId
) {}
