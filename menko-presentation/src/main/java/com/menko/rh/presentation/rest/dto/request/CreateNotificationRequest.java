package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateNotificationRequest(
        @NotNull UUID   recipientId,
        UUID            filialeId,
        @NotBlank String type,
        @NotBlank String title,
        @NotBlank String body,
        String          referenceType,
        UUID            referenceId
) {}
