package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

public record UpdateLeaveTypeRequest(

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 100)
        String label,

        boolean paid,

        boolean requiresMedicalCertificate,

        @Min(1) @Max(365)
        Integer maxDaysPerYear,

        @Min(0) @Max(365)
        int defaultDays,

        boolean active
) {}
