package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddCriteriaRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 500) String description,
        @NotNull @DecimalMin("0.01") @DecimalMax("1.00") BigDecimal weight,
        @Min(1) @Max(100) int maxScore
) {}
