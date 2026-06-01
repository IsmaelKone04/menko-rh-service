package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AddProgressRequest(
        @Min(0) @Max(100) int progressValue,
        String comment
) {}
