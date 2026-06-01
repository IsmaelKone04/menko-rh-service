package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class WebhookConfig {
    private UUID         id;
    private UUID         filialeId;
    private String       url;
    private String       secret;
    private List<String> events;
    private boolean      enabled;
    private Instant      createdAt;
    private Instant      updatedAt;
}
