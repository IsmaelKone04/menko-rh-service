package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CheckOutRequest(

        @NotNull(message = "L'employé est obligatoire")
        UUID employeeId,

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @NotNull(message = "L'heure de pointage est obligatoire")
        LocalDateTime checkOut
) {}
