package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class EvaluationCriteriaResponse {
    private UUID id;
    private UUID templateId;
    private String name;
    private String description;
    private BigDecimal weight;
    private BigDecimal maxScore;
    private int displayOrder;
}
