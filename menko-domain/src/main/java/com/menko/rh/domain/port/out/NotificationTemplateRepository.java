package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.NotificationTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationTemplateRepository {
    NotificationTemplate save(NotificationTemplate template);
    Optional<NotificationTemplate> findById(UUID id);
    Optional<NotificationTemplate> findByFilialeAndEventType(UUID filialeId, String eventType);
    List<NotificationTemplate> findByFiliale(UUID filialeId);
    void delete(UUID id);
}
