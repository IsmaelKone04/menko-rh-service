package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class ShiftType {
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
