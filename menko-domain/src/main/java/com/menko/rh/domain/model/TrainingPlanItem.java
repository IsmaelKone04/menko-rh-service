package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class TrainingPlanItem {

    private final UUID       id;
    private final UUID       planId;
    private final UUID       catalogId;
    private final int        plannedSessions;
    private final BigDecimal allocatedBudget;
}
