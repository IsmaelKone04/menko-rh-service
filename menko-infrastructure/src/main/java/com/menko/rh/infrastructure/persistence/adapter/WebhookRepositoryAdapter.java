package com.menko.rh.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.menko.rh.domain.model.WebhookConfig;
import com.menko.rh.domain.model.WebhookDeliveryLog;
import com.menko.rh.domain.port.out.WebhookRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.WebhookConfigJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.WebhookDeliveryLogJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.WebhookConfigJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.WebhookDeliveryLogJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WebhookRepositoryAdapter implements WebhookRepository {

    private final WebhookConfigJpaRepository     configRepo;
    private final WebhookDeliveryLogJpaRepository logRepo;
    private final ObjectMapper                   objectMapper;

    @Override
    public WebhookConfig saveConfig(WebhookConfig config) {
        return toDomain(configRepo.save(toEntity(config)));
    }

    @Override
    public Optional<WebhookConfig> findConfigById(UUID id) {
        return configRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<WebhookConfig> findConfigsByFiliale(UUID filialeId) {
        return configRepo.findByFilialeId(filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteConfig(UUID id) {
        configRepo.deleteById(id);
    }

    @Override
    public WebhookDeliveryLog saveLog(WebhookDeliveryLog log) {
        return toDomain(logRepo.save(toEntity(log)));
    }

    @Override
    public PagedResult<WebhookDeliveryLog> findLogsByConfig(UUID webhookConfigId, int page, int size) {
        Page<WebhookDeliveryLogJpaEntity> result = logRepo.findByWebhookConfigId(
                webhookConfigId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @SneakyThrows
    private WebhookConfig toDomain(WebhookConfigJpaEntity e) {
        List<String> events = objectMapper.readValue(e.getEvents(), new TypeReference<>() {});
        return WebhookConfig.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .url(e.getUrl())
                .secret(e.getSecret())
                .events(events)
                .enabled(e.isEnabled())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    @SneakyThrows
    private WebhookConfigJpaEntity toEntity(WebhookConfig c) {
        String events = objectMapper.writeValueAsString(c.getEvents());
        return WebhookConfigJpaEntity.builder()
                .id(c.getId())
                .filialeId(c.getFilialeId())
                .url(c.getUrl())
                .secret(c.getSecret())
                .events(events)
                .enabled(c.isEnabled())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private WebhookDeliveryLog toDomain(WebhookDeliveryLogJpaEntity e) {
        return WebhookDeliveryLog.builder()
                .id(e.getId())
                .webhookConfigId(e.getWebhookConfigId())
                .eventType(e.getEventType())
                .payload(e.getPayload())
                .httpStatus(e.getHttpStatus())
                .responseBody(e.getResponseBody())
                .attemptCount(e.getAttemptCount())
                .deliveredAt(e.getDeliveredAt())
                .errorMessage(e.getErrorMessage())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private WebhookDeliveryLogJpaEntity toEntity(WebhookDeliveryLog l) {
        return WebhookDeliveryLogJpaEntity.builder()
                .id(l.getId())
                .webhookConfigId(l.getWebhookConfigId())
                .eventType(l.getEventType())
                .payload(l.getPayload())
                .httpStatus(l.getHttpStatus())
                .responseBody(l.getResponseBody())
                .attemptCount(l.getAttemptCount())
                .deliveredAt(l.getDeliveredAt())
                .errorMessage(l.getErrorMessage())
                .createdAt(l.getCreatedAt())
                .build();
    }
}
