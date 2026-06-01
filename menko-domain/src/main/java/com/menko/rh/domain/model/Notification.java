package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Notification {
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
