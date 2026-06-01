package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.exception.TrainingCatalogNotFoundException;
import com.menko.rh.domain.exception.TrainingSessionNotFoundException;
import com.menko.rh.domain.model.TrainingSession;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.port.in.TrainingSessionUseCase;
import com.menko.rh.domain.port.out.TrainingCatalogRepositoryPort;
import com.menko.rh.domain.port.out.TrainingSessionRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingSessionUseCaseImpl implements TrainingSessionUseCase {

    private final TrainingSessionRepositoryPort  sessionRepository;
    private final TrainingCatalogRepositoryPort  catalogRepository;

    @Override
    @Transactional
    public TrainingSession createSession(CreateSessionCommand command) {
        catalogRepository.findById(command.catalogId())
                .orElseThrow(() -> new TrainingCatalogNotFoundException(command.catalogId()));

        LocalDateTime now = LocalDateTime.now();
        TrainingSession session = sessionRepository.save(TrainingSession.builder()
                .id(UUID.randomUUID())
                .catalogId(command.catalogId())
                .startDate(command.startDate())
                .endDate(command.endDate())
                .location(command.location())
                .maxParticipants(command.maxParticipants())
                .status(TrainingSessionStatus.PLANNED)
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Session formation créée : id={}, catalogId={}", session.getId(), command.catalogId());
        return session;
    }

    @Override
    @Transactional
    public TrainingSession updateSession(UUID id, UUID filialeId, UpdateSessionCommand command) {
        TrainingSession session = findInFiliale(id, filialeId);
        if (session.getStatus() == TrainingSessionStatus.CANCELLED) {
            throw new InvalidEvaluationStatusException(
                    TrainingSessionStatus.CANCELLED.name(), "PLANNED/IN_PROGRESS");
        }
        return sessionRepository.save(session.toBuilder()
                .startDate(command.startDate())
                .endDate(command.endDate())
                .location(command.location())
                .maxParticipants(command.maxParticipants())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingSession getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingSession> listByCatalog(UUID catalogId, UUID filialeId,
                                                       TrainingSessionStatus status, int page, int size) {
        return sessionRepository.findByCatalogId(catalogId, status, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingSession> listUpcoming(UUID filialeId, int page, int size) {
        return sessionRepository.findUpcomingByFilialeId(filialeId, LocalDate.now(), page, size);
    }

    @Override
    @Transactional
    public void cancelSession(UUID id, UUID filialeId) {
        TrainingSession session = findInFiliale(id, filialeId);
        sessionRepository.save(session.toBuilder()
                .status(TrainingSessionStatus.CANCELLED)
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Session formation annulée : id={}", id);
    }

    private TrainingSession findInFiliale(UUID id, UUID filialeId) {
        return sessionRepository.findByIdAndCatalogFilialeId(id, filialeId)
                .orElseThrow(() -> new TrainingSessionNotFoundException(id));
    }
}
