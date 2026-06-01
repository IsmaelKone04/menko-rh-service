package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class TrainingPlanItemResponse {
    private UUID id;
    private UUID planId;
    private UUID catalogId;
    private int plannedSessions;
    private BigDecimal allocatedBudget;
}
