package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

public record CreateLeaveTypeRequest(

        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 50)
        @Pattern(regexp = "^[A-Z0-9_]+$", message = "Le code ne doit contenir que des majuscules, chiffres et underscores")
        String code,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100)
        String label,

        boolean paid,

        boolean requiresMedicalCertificate,

        @Min(1) @Max(365)
        Integer maxDaysPerYear,

        @Min(0) @Max(365)
        int defaultDays
) {}
