package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.WebhookConfig;
import com.menko.rh.domain.model.WebhookDeliveryLog;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.UUID;

public interface WebhookUseCase {

    WebhookConfig createWebhook(CreateWebhookCommand command);

    WebhookConfig updateWebhook(UUID id, UUID filialeId, UpdateWebhookCommand command);

    void deleteWebhook(UUID id, UUID filialeId);

    WebhookConfig getById(UUID id, UUID filialeId);

    List<WebhookConfig> listByFiliale(UUID filialeId);

    WebhookConfig toggleEnabled(UUID id, UUID filialeId);

    PagedResult<WebhookDeliveryLog> getDeliveryLogs(UUID webhookConfigId, UUID filialeId, int page, int size);

    record CreateWebhookCommand(
            UUID         filialeId,
            String       url,
            String       secret,
            List<String> events
    ) {}

    record UpdateWebhookCommand(
            String       url,
            String       secret,
            List<String> events
    ) {}
}
