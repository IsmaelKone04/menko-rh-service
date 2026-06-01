package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateMedicalVisitRequest(
        @NotNull UUID              employeeId,
        @NotNull LocalDate         visitDate,
        @NotNull MedicalVisitType  visitType,
        @NotNull MedicalVisitResult result,
        String                     doctorName,
        LocalDate                  nextVisitDate,
        String                     restrictions,
        String                     notes
) {}
