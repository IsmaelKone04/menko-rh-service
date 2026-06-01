package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.ObjectiveProgress;
import com.menko.rh.domain.port.out.ObjectiveProgressRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.ObjectiveProgressJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.ObjectiveProgressJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ObjectiveProgressRepositoryAdapter implements ObjectiveProgressRepositoryPort {

    private final ObjectiveProgressJpaRepository jpaRepository;

    @Override
    public ObjectiveProgress save(ObjectiveProgress progress) {
        return toDomain(jpaRepository.save(toEntity(progress)));
    }

    @Override
    public List<ObjectiveProgress> findByObjectiveId(UUID objectiveId) {
        return jpaRepository.findByObjectiveIdOrderByNotedAtDesc(objectiveId)
                .stream().map(this::toDomain).toList();
    }

    private ObjectiveProgress toDomain(ObjectiveProgressJpaEntity e) {
        return ObjectiveProgress.builder()
                .id(e.getId())
                .objectiveId(e.getObjectiveId())
                .note(e.getNote())
                .progressPct(e.getProgressPct())
                .notedBy(e.getNotedBy())
                .notedAt(e.getNotedAt())
                .build();
    }

    private ObjectiveProgressJpaEntity toEntity(ObjectiveProgress p) {
        return ObjectiveProgressJpaEntity.builder()
                .id(p.getId())
                .objectiveId(p.getObjectiveId())
                .note(p.getNote())
                .progressPct(p.getProgressPct())
                .notedBy(p.getNotedBy())
                .notedAt(p.getNotedAt())
                .build();
    }
}
