package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.NotificationTemplate;

import java.util.List;
import java.util.UUID;

public interface NotificationTemplateUseCase {

    NotificationTemplate createTemplate(CreateTemplateCommand command);

    NotificationTemplate updateTemplate(UUID id, UUID filialeId, UpdateTemplateCommand command);

    NotificationTemplate getById(UUID id, UUID filialeId);

    List<NotificationTemplate> listByFiliale(UUID filialeId);

    NotificationTemplate toggleEnabled(UUID id, UUID filialeId);

    void deleteTemplate(UUID id, UUID filialeId);

    record CreateTemplateCommand(
            UUID   filialeId,
            String eventType,
            String titleTemplate,
            String bodyTemplate
    ) {}

    record UpdateTemplateCommand(
            String titleTemplate,
            String bodyTemplate
    ) {}
}
