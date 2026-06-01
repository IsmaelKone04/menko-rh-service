package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EvaluationScore {

    private final UUID       id;
    private final UUID       evaluationId;
    private final UUID       criteriaId;
    private final BigDecimal score;
    private final String     comment;
}
