package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class EvaluationScoreResponse {
    private UUID id;
    private UUID evaluationId;
    private UUID criteriaId;
    private BigDecimal score;
    private String comment;
}
