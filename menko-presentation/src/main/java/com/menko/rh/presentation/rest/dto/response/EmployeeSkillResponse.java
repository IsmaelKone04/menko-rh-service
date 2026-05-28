package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class EmployeeSkillResponse {
    private final UUID          id;
    private final UUID          employeeId;
    private final UUID          skillId;
    private final int           currentLevel;
    private final String        levelLabel;
    private final String        notes;
    private final UUID          validatedBy;
    private final LocalDateTime validatedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
