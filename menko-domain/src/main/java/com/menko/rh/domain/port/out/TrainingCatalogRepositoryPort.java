package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.TrainingCatalog;
import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface TrainingCatalogRepositoryPort {

    TrainingCatalog save(TrainingCatalog catalog);

    Optional<TrainingCatalog> findById(UUID id);

    Optional<TrainingCatalog> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<TrainingCatalog> findByFilialeId(UUID filialeId, TrainingType type, int page, int size);

    boolean existsById(UUID id);
}
