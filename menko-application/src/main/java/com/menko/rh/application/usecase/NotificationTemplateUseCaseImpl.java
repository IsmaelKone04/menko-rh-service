package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateNotificationTemplateException;
import com.menko.rh.domain.exception.NotificationTemplateNotFoundException;
import com.menko.rh.domain.model.NotificationTemplate;
import com.menko.rh.domain.port.in.NotificationTemplateUseCase;
import com.menko.rh.domain.port.out.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationTemplateUseCaseImpl implements NotificationTemplateUseCase {

    private final NotificationTemplateRepository templateRepository;

    @Override
    public NotificationTemplate createTemplate(CreateTemplateCommand command) {
        templateRepository.findByFilialeAndEventType(command.filialeId(), command.eventType())
                .ifPresent(t -> { throw new DuplicateNotificationTemplateException(command.eventType()); });
        NotificationTemplate template = NotificationTemplate.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .eventType(command.eventType())
                .titleTemplate(command.titleTemplate())
                .bodyTemplate(command.bodyTemplate())
                .enabled(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return templateRepository.save(template);
    }

    @Override
    public NotificationTemplate updateTemplate(UUID id, UUID filialeId, UpdateTemplateCommand command) {
        NotificationTemplate template = findOrThrow(id, filialeId);
        NotificationTemplate updated = template.toBuilder()
                .titleTemplate(command.titleTemplate())
                .bodyTemplate(command.bodyTemplate())
                .updatedAt(Instant.now())
                .build();
        return templateRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationTemplate getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationTemplate> listByFiliale(UUID filialeId) {
        return templateRepository.findByFiliale(filialeId);
    }

    @Override
    public NotificationTemplate toggleEnabled(UUID id, UUID filialeId) {
        NotificationTemplate template = findOrThrow(id, filialeId);
        NotificationTemplate updated = template.toBuilder()
                .enabled(!template.isEnabled())
                .updatedAt(Instant.now())
                .build();
        return templateRepository.save(updated);
    }

    @Override
    public void deleteTemplate(UUID id, UUID filialeId) {
        findOrThrow(id, filialeId);
        templateRepository.delete(id);
    }

    private NotificationTemplate findOrThrow(UUID id, UUID filialeId) {
        return templateRepository.findById(id)
                .filter(t -> t.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new NotificationTemplateNotFoundException(id.toString()));
    }
}
