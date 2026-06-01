package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.TrainingPlan;
import com.menko.rh.domain.model.TrainingPlanItem;
import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.domain.port.out.TrainingPlanRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.TrainingPlanItemJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.TrainingPlanJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TrainingPlanItemJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.TrainingPlanJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingPlanRepositoryAdapter implements TrainingPlanRepositoryPort {

    private final TrainingPlanJpaRepository     planRepository;
    private final TrainingPlanItemJpaRepository itemRepository;

    @Override
    public TrainingPlan save(TrainingPlan plan) {
        return toDomain(planRepository.save(toEntity(plan)));
    }

    @Override
    public Optional<TrainingPlan> findById(UUID id) {
        return planRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<TrainingPlan> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return planRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<TrainingPlan> findByFilialeId(UUID filialeId, TrainingPlanStatus status, int page, int size) {
        Page<TrainingPlanJpaEntity> result =
                planRepository.findByFilialeId(filialeId, status, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean existsByFilialeIdAndYear(UUID filialeId, int year) {
        return planRepository.existsByFilialeIdAndYear(filialeId, year);
    }

    @Override
    public boolean existsById(UUID id) {
        return planRepository.existsById(id);
    }

    private TrainingPlan toDomain(TrainingPlanJpaEntity e) {
        List<TrainingPlanItem> items = itemRepository.findByPlanId(e.getId())
                .stream().map(this::itemToDomain).toList();
        return TrainingPlan.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .year(e.getYear())
                .budget(e.getBudget())
                .status(e.getStatus())
                .approvedBy(e.getApprovedBy())
                .approvedAt(e.getApprovedAt())
                .items(items)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private TrainingPlanJpaEntity toEntity(TrainingPlan p) {
        return TrainingPlanJpaEntity.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .year(p.getYear())
                .budget(p.getBudget())
                .status(p.getStatus())
                .approvedBy(p.getApprovedBy())
                .approvedAt(p.getApprovedAt())
                .build();
    }

    private TrainingPlanItem itemToDomain(TrainingPlanItemJpaEntity e) {
        return TrainingPlanItem.builder()
                .id(e.getId())
                .planId(e.getPlanId())
                .catalogId(e.getCatalogId())
                .plannedSessions(e.getPlannedSessions())
                .allocatedBudget(e.getAllocatedBudget())
                .build();
    }
}
