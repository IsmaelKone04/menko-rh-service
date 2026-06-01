package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record CreateWebhookRequest(
        @NotBlank @URL String url,
        String              secret,
        @NotEmpty List<String> events
) {}
