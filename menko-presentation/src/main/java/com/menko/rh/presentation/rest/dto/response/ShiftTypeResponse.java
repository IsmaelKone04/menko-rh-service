package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder
public class ShiftTypeResponse {
    private UUID      id;
    private UUID      filialeId;
    private String    name;
    private LocalTime startTime;
    private LocalTime endTime;
    private int       breakDurationMinutes;
    private String    color;
    private boolean   active;
    private Instant   createdAt;
    private Instant   updatedAt;
}
