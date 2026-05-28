package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.ContractType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ChangeContractRequest(
        @NotNull(message = "Le nouveau type de contrat est obligatoire")
        ContractType newContractType,

        LocalDate newEndDate
) {}
