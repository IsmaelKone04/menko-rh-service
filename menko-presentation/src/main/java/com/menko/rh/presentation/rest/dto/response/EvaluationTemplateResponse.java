package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.EvaluationType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class EvaluationTemplateResponse {
    private UUID id;
    private String name;
    private EvaluationType type;
    private UUID filialeId;
    private boolean active;
    private List<EvaluationCriteriaResponse> criteria;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
