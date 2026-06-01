package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.TrainingPlanItem;
import com.menko.rh.domain.port.out.TrainingPlanItemRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.TrainingPlanItemJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TrainingPlanItemJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingPlanItemRepositoryAdapter implements TrainingPlanItemRepositoryPort {

    private final TrainingPlanItemJpaRepository jpaRepository;

    @Override
    public TrainingPlanItem save(TrainingPlanItem item) {
        return toDomain(jpaRepository.save(toEntity(item)));
    }

    @Override
    public Optional<TrainingPlanItem> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<TrainingPlanItem> findByPlanId(UUID planId) {
        return jpaRepository.findByPlanId(planId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByPlanId(UUID planId) {
        jpaRepository.deleteByPlanId(planId);
    }

    private TrainingPlanItem toDomain(TrainingPlanItemJpaEntity e) {
        return TrainingPlanItem.builder()
                .id(e.getId())
                .planId(e.getPlanId())
                .catalogId(e.getCatalogId())
                .plannedSessions(e.getPlannedSessions())
                .allocatedBudget(e.getAllocatedBudget())
                .build();
    }

    private TrainingPlanItemJpaEntity toEntity(TrainingPlanItem i) {
        return TrainingPlanItemJpaEntity.builder()
                .id(i.getId())
                .planId(i.getPlanId())
                .catalogId(i.getCatalogId())
                .plannedSessions(i.getPlannedSessions())
                .allocatedBudget(i.getAllocatedBudget())
                .build();
    }
}
