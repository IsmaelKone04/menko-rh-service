package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.WorkAccidentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAccidentStatusRequest(
        @NotNull WorkAccidentStatus status
) {}
