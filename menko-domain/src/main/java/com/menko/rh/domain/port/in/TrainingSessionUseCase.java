package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.TrainingSession;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.UUID;

public interface TrainingSessionUseCase {

    record CreateSessionCommand(
            UUID catalogId,
            LocalDate startDate,
            LocalDate endDate,
            String location,
            int maxParticipants,
            UUID createdBy
    ) {}

    record UpdateSessionCommand(
            LocalDate startDate,
            LocalDate endDate,
            String location,
            int maxParticipants
    ) {}

    TrainingSession createSession(CreateSessionCommand command);

    TrainingSession updateSession(UUID id, UUID filialeId, UpdateSessionCommand command);

    TrainingSession getById(UUID id, UUID filialeId);

    PagedResult<TrainingSession> listByCatalog(UUID catalogId, UUID filialeId, TrainingSessionStatus status, int page, int size);

    PagedResult<TrainingSession> listUpcoming(UUID filialeId, int page, int size);

    void cancelSession(UUID id, UUID filialeId);
}
