package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.NotificationTemplate;
import com.menko.rh.domain.port.out.NotificationTemplateRepository;
import com.menko.rh.infrastructure.persistence.entity.NotificationTemplateJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.NotificationTemplateJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationTemplateRepositoryAdapter implements NotificationTemplateRepository {

    private final NotificationTemplateJpaRepository jpaRepository;

    @Override
    public NotificationTemplate save(NotificationTemplate template) {
        return toDomain(jpaRepository.save(toEntity(template)));
    }

    @Override
    public Optional<NotificationTemplate> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<NotificationTemplate> findByFilialeAndEventType(UUID filialeId, String eventType) {
        return jpaRepository.findByFilialeIdAndEventType(filialeId, eventType).map(this::toDomain);
    }

    @Override
    public List<NotificationTemplate> findByFiliale(UUID filialeId) {
        return jpaRepository.findByFilialeId(filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private NotificationTemplate toDomain(NotificationTemplateJpaEntity e) {
        return NotificationTemplate.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .eventType(e.getEventType())
                .titleTemplate(e.getTitleTemplate())
                .bodyTemplate(e.getBodyTemplate())
                .enabled(e.isEnabled())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private NotificationTemplateJpaEntity toEntity(NotificationTemplate t) {
        return NotificationTemplateJpaEntity.builder()
                .id(t.getId())
                .filialeId(t.getFilialeId())
                .eventType(t.getEventType())
                .titleTemplate(t.getTitleTemplate())
                .bodyTemplate(t.getBodyTemplate())
                .enabled(t.isEnabled())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
