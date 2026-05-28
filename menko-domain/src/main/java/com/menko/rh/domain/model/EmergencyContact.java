package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EmergencyContact {

    private final UUID id;
    private final UUID employeeId;
    private final String name;
    private final String relationship;
    private final String phonePrimary;
    private final String phoneSecondary;
    private final String email;
    private boolean primary;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
