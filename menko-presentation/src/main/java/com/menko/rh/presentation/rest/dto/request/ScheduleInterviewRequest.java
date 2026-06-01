package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.InterviewType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScheduleInterviewRequest(
        @NotNull UUID candidateId,
        @NotNull UUID interviewerId,
        @NotNull LocalDateTime scheduledAt,
        @NotNull InterviewType type,
        @Size(max = 200) String location,
        String notes
) {}
