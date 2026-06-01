package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.ContractType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateJobPostingRequest(
        UUID departmentId,
        UUID positionId,
        @NotBlank @Size(max = 200) String title,
        String description,
        String requirements,
        @NotNull ContractType contractType
) {}
