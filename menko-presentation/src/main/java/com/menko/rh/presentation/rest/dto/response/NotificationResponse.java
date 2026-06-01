package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class NotificationResponse {
    private UUID    id;
    private UUID    recipientId;
    private UUID    filialeId;
    private String  type;
    private String  title;
    private String  body;
    private boolean read;
    private Instant readAt;
    private String  referenceType;
    private UUID    referenceId;
    private Instant createdAt;
}
