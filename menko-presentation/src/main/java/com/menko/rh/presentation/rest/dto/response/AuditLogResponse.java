package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AuditLogResponse {
    private final UUID id;
    private final UUID actorId;
    private final String actorEmail;
    private final String action;
    private final String entityType;
    private final UUID entityId;
    private final String ipAddress;
    private final UUID filialeId;
    private final boolean success;
    private final String errorMessage;
    private final LocalDateTime createdAt;
}
