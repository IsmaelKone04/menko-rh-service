package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class WebhookDeliveryLog {
    private UUID    id;
    private UUID    webhookConfigId;
    private String  eventType;
    private String  payload;
    private Integer httpStatus;
    private String  responseBody;
    private int     attemptCount;
    private Instant deliveredAt;
    private String  errorMessage;
    private Instant createdAt;
}
