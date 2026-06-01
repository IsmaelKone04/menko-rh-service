package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.PayrollElementType;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record UpdatePayrollElementRequest(
        PayrollElementType elementType,
        String label,
        @DecimalMin("0.01") BigDecimal amount,
        String description
) {}
