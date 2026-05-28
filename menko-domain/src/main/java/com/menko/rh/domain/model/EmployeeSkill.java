package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EmployeeSkill {

    private final UUID          id;
    private final UUID          employeeId;
    private final UUID          skillId;
    private final int           currentLevel;
    private final String        notes;
    private final UUID          validatedBy;
    private final LocalDateTime validatedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final UUID          createdBy;
    private final UUID          updatedBy;
}
