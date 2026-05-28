package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignManagerRequest(
        @NotNull(message = "L'identifiant du manager est obligatoire")
        UUID managerUserId
) {}
