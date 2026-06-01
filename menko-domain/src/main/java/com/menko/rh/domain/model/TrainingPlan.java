package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class TrainingPlan {

    private final UUID               id;
    private final UUID               filialeId;
    private final int                year;
    private final BigDecimal         budget;
    private final TrainingPlanStatus status;
    private final UUID               approvedBy;
    private final LocalDateTime      approvedAt;
    private final List<TrainingPlanItem> items;
    private final LocalDateTime      createdAt;
    private final LocalDateTime      updatedAt;
}
