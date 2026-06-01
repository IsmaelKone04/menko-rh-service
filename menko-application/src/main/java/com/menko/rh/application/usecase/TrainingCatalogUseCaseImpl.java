package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.TrainingCatalogNotFoundException;
import com.menko.rh.domain.model.TrainingCatalog;
import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.domain.port.in.TrainingCatalogUseCase;
import com.menko.rh.domain.port.out.TrainingCatalogRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingCatalogUseCaseImpl implements TrainingCatalogUseCase {

    private final TrainingCatalogRepositoryPort catalogRepository;

    @Override
    @Transactional
    public TrainingCatalog createCatalog(CreateCatalogCommand command) {
        LocalDateTime now = LocalDateTime.now();
        TrainingCatalog catalog = catalogRepository.save(TrainingCatalog.builder()
                .id(UUID.randomUUID())
                .title(command.title())
                .description(command.description())
                .type(command.type())
                .durationHours(command.durationHours())
                .cost(command.cost())
                .provider(command.provider())
                .filialeId(command.filialeId())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Catalogue formation créé : id={}, title={}, filiale={}", catalog.getId(), command.title(), command.filialeId());
        return catalog;
    }

    @Override
    @Transactional
    public TrainingCatalog updateCatalog(UUID id, UUID filialeId, UpdateCatalogCommand command) {
        TrainingCatalog catalog = findInFiliale(id, filialeId);
        return catalogRepository.save(catalog.toBuilder()
                .title(command.title())
                .description(command.description())
                .type(command.type())
                .durationHours(command.durationHours())
                .cost(command.cost())
                .provider(command.provider())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingCatalog getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingCatalog> listByFiliale(UUID filialeId, TrainingType type, int page, int size) {
        return catalogRepository.findByFilialeId(filialeId, type, page, size);
    }

    @Override
    @Transactional
    public void deactivateCatalog(UUID id, UUID filialeId) {
        TrainingCatalog catalog = findInFiliale(id, filialeId);
        catalogRepository.save(catalog.toBuilder()
                .active(false)
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Catalogue formation désactivé : id={}", id);
    }

    @Override
    @Transactional
    public void activateCatalog(UUID id, UUID filialeId) {
        TrainingCatalog catalog = findInFiliale(id, filialeId);
        catalogRepository.save(catalog.toBuilder()
                .active(true)
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Catalogue formation activé : id={}", id);
    }

    private TrainingCatalog findInFiliale(UUID id, UUID filialeId) {
        return catalogRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new TrainingCatalogNotFoundException(id));
    }
}
