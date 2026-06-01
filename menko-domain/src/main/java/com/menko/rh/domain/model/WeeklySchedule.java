package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class WeeklySchedule {
    private UUID           id;
    private UUID           filialeId;
    private UUID           departmentId;
    private LocalDate      weekStart;
    private ScheduleStatus status;
    private UUID           createdBy;
    private Instant        publishedAt;
    private Instant        createdAt;
    private Instant        updatedAt;
}
