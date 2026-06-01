package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateNotificationTemplateRequest(
        @NotBlank String titleTemplate,
        @NotBlank String bodyTemplate
) {}
