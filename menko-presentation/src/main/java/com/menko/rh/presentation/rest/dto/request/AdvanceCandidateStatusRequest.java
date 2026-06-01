package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.CandidateStatus;
import jakarta.validation.constraints.NotNull;

public record AdvanceCandidateStatusRequest(
        @NotNull CandidateStatus status
) {}
