package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CheckInRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "L'heure de pointage est obligatoire")
        LocalDateTime checkIn
) {}
