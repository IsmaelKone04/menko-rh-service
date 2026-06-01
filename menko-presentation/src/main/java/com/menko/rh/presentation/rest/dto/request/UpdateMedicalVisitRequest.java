package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.MedicalVisitResult;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateMedicalVisitRequest(
        @NotNull MedicalVisitResult result,
        String                      doctorName,
        LocalDate                   nextVisitDate,
        String                      restrictions,
        String                      notes
) {}
