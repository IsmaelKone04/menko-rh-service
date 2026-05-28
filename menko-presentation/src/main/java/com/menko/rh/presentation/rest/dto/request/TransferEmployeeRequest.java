package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransferEmployeeRequest(
        @NotNull(message = "La filiale de destination est obligatoire")
        UUID newFilialeId,

        @NotNull(message = "Le département de destination est obligatoire")
        UUID newDepartmentId,

        @NotNull(message = "Le poste de destination est obligatoire")
        UUID newPositionId
) {}
