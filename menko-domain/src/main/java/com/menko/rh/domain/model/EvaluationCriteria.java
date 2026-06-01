package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EvaluationCriteria {

    private final UUID       id;
    private final UUID       templateId;
    private final String     name;
    private final String     description;
    private final BigDecimal maxScore;
    private final BigDecimal weight;
    private final int        displayOrder;
}
