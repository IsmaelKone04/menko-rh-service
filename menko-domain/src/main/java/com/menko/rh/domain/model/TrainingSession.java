package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class TrainingSession {

    private final UUID                  id;
    private final UUID                  catalogId;
    private final LocalDate             startDate;
    private final LocalDate             endDate;
    private final String                location;
    private final int                   maxParticipants;
    private final TrainingSessionStatus status;
    private final LocalDateTime         createdAt;
    private final LocalDateTime         updatedAt;
}
