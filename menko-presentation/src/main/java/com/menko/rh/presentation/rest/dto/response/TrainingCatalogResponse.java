package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.TrainingType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TrainingCatalogResponse {
    private UUID id;
    private String title;
    private String description;
    private TrainingType type;
    private int durationHours;
    private BigDecimal cost;
    private String provider;
    private UUID filialeId;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
