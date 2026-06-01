package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SubmitEvaluationScoresRequest(
        @NotEmpty @Valid List<ScoreEntryRequest> scores,
        String generalComment
) {
    public record ScoreEntryRequest(
            @NotNull UUID criteriaId,
            @NotNull @DecimalMin("0") BigDecimal score,
            String comment
    ) {}
}
