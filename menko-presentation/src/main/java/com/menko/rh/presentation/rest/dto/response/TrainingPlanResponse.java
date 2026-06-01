package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.TrainingPlanStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class TrainingPlanResponse {
    private UUID id;
    private UUID filialeId;
    private int year;
    private BigDecimal budget;
    private TrainingPlanStatus status;
    private UUID approvedBy;
    private LocalDateTime approvedAt;
    private List<TrainingPlanItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
