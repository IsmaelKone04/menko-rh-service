package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.TrainingType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateTrainingCatalogRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 1000) String description,
        @NotNull TrainingType type,
        @Min(1) int durationHours,
        @DecimalMin("0") BigDecimal cost,
        @Size(max = 200) String provider
) {}
