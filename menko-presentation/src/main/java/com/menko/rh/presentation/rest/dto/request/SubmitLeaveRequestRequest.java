package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record SubmitLeaveRequestRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "Le type de congé est obligatoire")
        UUID leaveTypeId,

        @NotNull(message = "La date de début est obligatoire")
        LocalDate startDate,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate endDate,

        boolean halfDay,

        @Pattern(regexp = "AM|PM", message = "La période demi-journée doit être AM ou PM")
        String halfDayPeriod,

        @Size(max = 1000)
        String reason,

        @Size(max = 500)
        String attachmentPath
) {}
