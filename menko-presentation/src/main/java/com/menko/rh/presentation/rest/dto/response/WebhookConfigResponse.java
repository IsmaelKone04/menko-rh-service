package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class WebhookConfigResponse {
    private UUID         id;
    private UUID         filialeId;
    private String       url;
    private List<String> events;
    private boolean      enabled;
    private Instant      createdAt;
    private Instant      updatedAt;
}
