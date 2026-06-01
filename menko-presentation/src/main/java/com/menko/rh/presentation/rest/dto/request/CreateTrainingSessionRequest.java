package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTrainingSessionRequest(
        @NotNull UUID catalogId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Size(max = 200) String location,
        @Min(1) int maxParticipants
) {}
