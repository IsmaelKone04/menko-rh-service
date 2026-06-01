package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateNotificationTemplateRequest(
        @NotBlank String eventType,
        @NotBlank String titleTemplate,
        @NotBlank String bodyTemplate
) {}
