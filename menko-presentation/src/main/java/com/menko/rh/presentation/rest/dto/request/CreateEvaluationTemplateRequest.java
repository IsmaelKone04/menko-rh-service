package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.EvaluationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEvaluationTemplateRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 500) String description,
        @NotNull EvaluationType type
) {}
