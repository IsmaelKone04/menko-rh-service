package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class PositionResponse {
    private final UUID id;
    private final UUID filialeId;
    private final UUID departmentId;
    private final String title;
    private final String code;
    private final String description;
    private final String responsibilities;
    private final String requiredQualifications;
    private final int level;
    private final BigDecimal minSalary;
    private final BigDecimal maxSalary;
    private final boolean active;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
