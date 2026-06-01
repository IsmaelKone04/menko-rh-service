package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.PayrollElementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePayrollElementRequest(
        @NotNull UUID employeeId,
        @NotNull PayrollElementType elementType,
        @NotNull @Min(2000) @Max(2100) Integer year,
        @NotNull @Min(1) @Max(12) Integer month,
        @NotBlank String label,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        String description
) {}
