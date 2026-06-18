package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class EvaluationResponse {
    private UUID id;
    private UUID employeeId;
    private UUID templateId;
    private UUID filialeId;
    private UUID evaluatorId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private EvaluationType type;
    private EvaluationStatus status;
    private BigDecimal overallScore;
    private String managerComment;
    private String rhComment;
    private String remarks;
    private String recommendations;
    private List<EvaluationScoreResponse> scores;
    private LocalDateTime submittedAt;
    private LocalDateTime managerValidatedAt;
    private LocalDateTime rhValidatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
