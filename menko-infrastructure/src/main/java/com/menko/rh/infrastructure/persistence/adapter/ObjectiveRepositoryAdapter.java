package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Objective;
import com.menko.rh.domain.model.ObjectiveProgress;
import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.domain.port.out.ObjectiveRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.ObjectiveJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.ObjectiveProgressJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.ObjectiveJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.ObjectiveProgressJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ObjectiveRepositoryAdapter implements ObjectiveRepositoryPort {

    private final ObjectiveJpaRepository         objectiveRepository;
    private final ObjectiveProgressJpaRepository progressRepository;

    @Override
    public Objective save(Objective objective) {
        return toDomain(objectiveRepository.save(toEntity(objective)));
    }

    @Override
    public Optional<Objective> findById(UUID id) {
        return objectiveRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Objective> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return objectiveRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<Objective> findByEmployee(UUID employeeId, UUID filialeId,
                                                  ObjectiveStatus status, int page, int size) {
        Page<ObjectiveJpaEntity> result =
                objectiveRepository.findByEmployee(employeeId, filialeId, status, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public List<Objective> findByEvaluationId(UUID evaluationId, UUID filialeId) {
        // Objectives ne sont pas liés à une évaluation dans le modèle de données actuel
        return List.of();
    }

    @Override
    public boolean existsById(UUID id) {
        return objectiveRepository.existsById(id);
    }

    private Objective toDomain(ObjectiveJpaEntity e) {
        List<ObjectiveProgress> progress = progressRepository
                .findByObjectiveIdOrderByNotedAtDesc(e.getId())
                .stream().map(this::progressToDomain).toList();
        return Objective.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .title(e.getTitle())
                .description(e.getDescription())
                .targetDate(e.getTargetDate())
                .status(e.getStatus())
                .createdBy(e.getCreatedBy())
                .progressHistory(progress)
                .managerValidatedAt(e.getManagerValidatedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private ObjectiveJpaEntity toEntity(Objective o) {
        return ObjectiveJpaEntity.builder()
                .id(o.getId())
                .employeeId(o.getEmployeeId())
                .filialeId(o.getFilialeId())
                .title(o.getTitle())
                .description(o.getDescription())
                .targetDate(o.getTargetDate())
                .status(o.getStatus())
                .createdBy(o.getCreatedBy())
                .managerValidatedAt(o.getManagerValidatedAt())
                .build();
    }

    private ObjectiveProgress progressToDomain(ObjectiveProgressJpaEntity e) {
        return ObjectiveProgress.builder()
                .id(e.getId())
                .objectiveId(e.getObjectiveId())
                .note(e.getNote())
                .progressPct(e.getProgressPct())
                .notedBy(e.getNotedBy())
                .notedAt(e.getNotedAt())
                .build();
    }
}
