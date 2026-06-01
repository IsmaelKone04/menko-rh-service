package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCertificationRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 200) String issuer,
        @NotNull LocalDate obtainedDate,
        LocalDate expiryDate
) {}
