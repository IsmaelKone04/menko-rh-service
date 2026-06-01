package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EvaluationTemplate {

    private final UUID              id;
    private final String            name;
    private final EvaluationType    type;
    private final UUID              filialeId;
    private final boolean           active;
    private final List<EvaluationCriteria> criteria;
    private final LocalDateTime     createdAt;
    private final LocalDateTime     updatedAt;
}
