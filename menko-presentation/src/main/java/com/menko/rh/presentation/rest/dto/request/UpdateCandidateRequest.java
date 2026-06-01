package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateCandidateRequest(
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 30) String phone,
        @Size(max = 500) String cvPath,
        @Min(0) @Max(100) Integer score,
        String notes
) {}
