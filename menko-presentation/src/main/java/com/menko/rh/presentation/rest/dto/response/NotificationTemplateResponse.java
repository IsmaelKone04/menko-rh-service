package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class NotificationTemplateResponse {
    private UUID    id;
    private UUID    filialeId;
    private String  eventType;
    private String  titleTemplate;
    private String  bodyTemplate;
    private boolean enabled;
    private Instant createdAt;
    private Instant updatedAt;
}
