package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class EmergencyContactResponse {
    private final UUID id;
    private final UUID employeeId;
    private final String name;
    private final String relationship;
    private final String phonePrimary;
    private final String phoneSecondary;
    private final String email;
    private final boolean primary;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
