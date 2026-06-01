package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompleteEnrollmentRequest(
        @NotNull LocalDate completionDate,
        @DecimalMin("0") BigDecimal score
) {}
