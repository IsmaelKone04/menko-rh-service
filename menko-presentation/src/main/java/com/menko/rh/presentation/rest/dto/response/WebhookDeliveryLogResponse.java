package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class WebhookDeliveryLogResponse {
    private UUID    id;
    private UUID    webhookConfigId;
    private String  eventType;
    private Integer httpStatus;
    private int     attemptCount;
    private Instant deliveredAt;
    private String  errorMessage;
    private Instant createdAt;
}
