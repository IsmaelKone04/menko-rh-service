package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.WebhookConfigNotFoundException;
import com.menko.rh.domain.model.WebhookConfig;
import com.menko.rh.domain.model.WebhookDeliveryLog;
import com.menko.rh.domain.port.in.WebhookUseCase;
import com.menko.rh.domain.port.out.WebhookRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class WebhookUseCaseImpl implements WebhookUseCase {

    private final WebhookRepository webhookRepository;

    @Override
    public WebhookConfig createWebhook(CreateWebhookCommand command) {
        WebhookConfig config = WebhookConfig.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .url(command.url())
                .secret(command.secret())
                .events(command.events())
                .enabled(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return webhookRepository.saveConfig(config);
    }

    @Override
    public WebhookConfig updateWebhook(UUID id, UUID filialeId, UpdateWebhookCommand command) {
        WebhookConfig config = findOrThrow(id, filialeId);
        WebhookConfig updated = config.toBuilder()
                .url(command.url())
                .secret(command.secret())
                .events(command.events())
                .updatedAt(Instant.now())
                .build();
        return webhookRepository.saveConfig(updated);
    }

    @Override
    public void deleteWebhook(UUID id, UUID filialeId) {
        findOrThrow(id, filialeId);
        webhookRepository.deleteConfig(id);
    }

    @Override
    @Transactional(readOnly = true)
    public WebhookConfig getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebhookConfig> listByFiliale(UUID filialeId) {
        return webhookRepository.findConfigsByFiliale(filialeId);
    }

    @Override
    public WebhookConfig toggleEnabled(UUID id, UUID filialeId) {
        WebhookConfig config = findOrThrow(id, filialeId);
        WebhookConfig updated = config.toBuilder()
                .enabled(!config.isEnabled())
                .updatedAt(Instant.now())
                .build();
        return webhookRepository.saveConfig(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<WebhookDeliveryLog> getDeliveryLogs(UUID webhookConfigId, UUID filialeId, int page, int size) {
        findOrThrow(webhookConfigId, filialeId);
        return webhookRepository.findLogsByConfig(webhookConfigId, page, size);
    }

    private WebhookConfig findOrThrow(UUID id, UUID filialeId) {
        return webhookRepository.findConfigById(id)
                .filter(c -> c.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new WebhookConfigNotFoundException(id.toString()));
    }
}
