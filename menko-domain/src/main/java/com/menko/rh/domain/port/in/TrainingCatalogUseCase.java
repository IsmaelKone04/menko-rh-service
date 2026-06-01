package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.TrainingCatalog;
import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.util.UUID;

public interface TrainingCatalogUseCase {

    record CreateCatalogCommand(
            String title,
            String description,
            TrainingType type,
            int durationHours,
            BigDecimal cost,
            String provider,
            UUID filialeId,
            UUID createdBy
    ) {}

    record UpdateCatalogCommand(
            String title,
            String description,
            TrainingType type,
            int durationHours,
            BigDecimal cost,
            String provider
    ) {}

    TrainingCatalog createCatalog(CreateCatalogCommand command);

    TrainingCatalog updateCatalog(UUID id, UUID filialeId, UpdateCatalogCommand command);

    TrainingCatalog getById(UUID id, UUID filialeId);

    PagedResult<TrainingCatalog> listByFiliale(UUID filialeId, TrainingType type, int page, int size);

    void deactivateCatalog(UUID id, UUID filialeId);

    void activateCatalog(UUID id, UUID filialeId);
}
