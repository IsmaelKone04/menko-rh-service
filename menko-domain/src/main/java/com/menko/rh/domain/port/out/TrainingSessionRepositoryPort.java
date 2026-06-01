package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.TrainingSession;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TrainingSessionRepositoryPort {

    TrainingSession save(TrainingSession session);

    Optional<TrainingSession> findById(UUID id);

    Optional<TrainingSession> findByIdAndCatalogFilialeId(UUID id, UUID filialeId);

    PagedResult<TrainingSession> findByCatalogId(UUID catalogId, TrainingSessionStatus status, int page, int size);

    PagedResult<TrainingSession> findUpcomingByFilialeId(UUID filialeId, LocalDate from, int page, int size);

    int countEnrollments(UUID sessionId);

    boolean existsById(UUID id);
}
