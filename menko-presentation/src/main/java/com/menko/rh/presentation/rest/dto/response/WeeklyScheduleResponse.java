package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.ScheduleStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class WeeklyScheduleResponse {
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
