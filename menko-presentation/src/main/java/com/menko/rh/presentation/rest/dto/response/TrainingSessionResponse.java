package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.TrainingSessionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TrainingSessionResponse {
    private UUID id;
    private UUID catalogId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private int maxParticipants;
    private TrainingSessionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
