package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Evaluation {

    private final UUID             id;
    private final UUID             employeeId;
    private final UUID             templateId;
    private final UUID             filialeId;
    private final UUID             evaluatorId;
    private final LocalDate        periodStart;
    private final LocalDate        periodEnd;
    private final EvaluationType   type;
    private final EvaluationStatus status;
    private final BigDecimal       overallScore;
    private final String           managerComment;
    private final String           rhComment;
    private final String           remarks;
    private final String           recommendations;
    private final List<EvaluationScore> scores;
    private final LocalDateTime    submittedAt;
    private final LocalDateTime    managerValidatedAt;
    private final LocalDateTime    rhValidatedAt;
    private final LocalDateTime    createdAt;
    private final LocalDateTime    updatedAt;
}
