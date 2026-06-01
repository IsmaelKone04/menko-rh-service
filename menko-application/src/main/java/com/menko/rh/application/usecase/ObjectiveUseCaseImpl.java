package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.exception.ObjectiveNotFoundException;
import com.menko.rh.domain.model.Objective;
import com.menko.rh.domain.model.ObjectiveProgress;
import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.domain.port.in.ObjectiveUseCase;
import com.menko.rh.domain.port.out.ObjectiveProgressRepositoryPort;
import com.menko.rh.domain.port.out.ObjectiveRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ObjectiveUseCaseImpl implements ObjectiveUseCase {

    private final ObjectiveRepositoryPort         objectiveRepository;
    private final ObjectiveProgressRepositoryPort progressRepository;

    @Override
    @Transactional
    public Objective createObjective(CreateObjectiveCommand command) {
        LocalDateTime now = LocalDateTime.now();
        Objective objective = objectiveRepository.save(Objective.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .title(command.title())
                .description(command.description())
                .targetDate(command.dueDate())
                .status(ObjectiveStatus.PENDING)
                .createdBy(command.createdBy())
                .progressHistory(List.of())
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Objectif créé : id={}, employeeId={}", objective.getId(), command.employeeId());
        return objective;
    }

    @Override
    @Transactional
    public Objective updateObjective(UUID id, UUID filialeId, UpdateObjectiveCommand command) {
        Objective objective = findInFiliale(id, filialeId);
        if (objective.getStatus() == ObjectiveStatus.COMPLETED || objective.getStatus() == ObjectiveStatus.CANCELLED) {
            throw new InvalidEvaluationStatusException(objective.getStatus().name(), "PENDING/IN_PROGRESS");
        }
        return objectiveRepository.save(objective.toBuilder()
                .title(command.title())
                .description(command.description())
                .targetDate(command.dueDate())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Objective getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Objective> listByEmployee(UUID employeeId, UUID filialeId,
                                                 ObjectiveStatus status, int page, int size) {
        return objectiveRepository.findByEmployee(employeeId, filialeId, status, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Objective> listByEvaluation(UUID evaluationId, UUID filialeId) {
        return objectiveRepository.findByEvaluationId(evaluationId, filialeId);
    }

    @Override
    @Transactional
    public ObjectiveProgress addProgress(UUID objectiveId, UUID filialeId, AddProgressCommand command) {
        Objective objective = findInFiliale(objectiveId, filialeId);
        if (objective.getStatus() == ObjectiveStatus.COMPLETED || objective.getStatus() == ObjectiveStatus.CANCELLED) {
            throw new InvalidEvaluationStatusException(objective.getStatus().name(), "PENDING/IN_PROGRESS");
        }

        ObjectiveProgress progress = progressRepository.save(ObjectiveProgress.builder()
                .id(UUID.randomUUID())
                .objectiveId(objectiveId)
                .note(command.comment())
                .progressPct(command.progressValue())
                .notedBy(command.reportedBy())
                .notedAt(LocalDateTime.now())
                .build());

        if (objective.getStatus() == ObjectiveStatus.PENDING && command.progressValue() > 0) {
            objectiveRepository.save(objective.toBuilder()
                    .status(ObjectiveStatus.IN_PROGRESS)
                    .updatedAt(LocalDateTime.now())
                    .build());
        }

        log.info("Progression ajoutée à l'objectif {} : {}%", objectiveId, command.progressValue());
        return progress;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObjectiveProgress> getProgress(UUID objectiveId, UUID filialeId) {
        findInFiliale(objectiveId, filialeId);
        return progressRepository.findByObjectiveId(objectiveId);
    }

    @Override
    @Transactional
    public Objective complete(UUID id, UUID filialeId) {
        Objective objective = findInFiliale(id, filialeId);
        if (objective.getStatus() == ObjectiveStatus.COMPLETED) {
            throw new InvalidEvaluationStatusException(objective.getStatus().name(), "COMPLETED");
        }
        if (objective.getStatus() == ObjectiveStatus.CANCELLED) {
            throw new InvalidEvaluationStatusException(objective.getStatus().name(), "COMPLETED");
        }
        return objectiveRepository.save(objective.toBuilder()
                .status(ObjectiveStatus.COMPLETED)
                .managerValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public Objective cancel(UUID id, UUID filialeId) {
        Objective objective = findInFiliale(id, filialeId);
        if (objective.getStatus() == ObjectiveStatus.COMPLETED || objective.getStatus() == ObjectiveStatus.CANCELLED) {
            throw new InvalidEvaluationStatusException(objective.getStatus().name(), "CANCELLED");
        }
        return objectiveRepository.save(objective.toBuilder()
                .status(ObjectiveStatus.CANCELLED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    private Objective findInFiliale(UUID id, UUID filialeId) {
        return objectiveRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new ObjectiveNotFoundException(id));
    }
}
