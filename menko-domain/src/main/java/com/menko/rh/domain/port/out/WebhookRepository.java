package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.WebhookConfig;
import com.menko.rh.domain.model.WebhookDeliveryLog;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WebhookRepository {
    WebhookConfig saveConfig(WebhookConfig config);
    Optional<WebhookConfig> findConfigById(UUID id);
    List<WebhookConfig> findConfigsByFiliale(UUID filialeId);
    void deleteConfig(UUID id);

    WebhookDeliveryLog saveLog(WebhookDeliveryLog log);
    PagedResult<WebhookDeliveryLog> findLogsByConfig(UUID webhookConfigId, int page, int size);
}
