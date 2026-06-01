package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.TimesheetStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record UpsertTimesheetRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        LocalDateTime checkIn,

        LocalDateTime checkOut,

        @NotNull(message = "Le statut est obligatoire")
        TimesheetStatus status,

        UUID leaveRequestId,

        String notes
) {}
