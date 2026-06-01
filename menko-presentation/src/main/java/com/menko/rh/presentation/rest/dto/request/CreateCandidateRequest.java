package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.CandidateSource;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCandidateRequest(
        UUID jobPostingId,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @Size(max = 500) String cvPath,
        CandidateSource source
) {}
