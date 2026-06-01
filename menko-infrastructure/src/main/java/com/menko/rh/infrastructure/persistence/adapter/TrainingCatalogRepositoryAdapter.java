package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.TrainingCatalog;
import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.domain.port.out.TrainingCatalogRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.TrainingCatalogJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TrainingCatalogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingCatalogRepositoryAdapter implements TrainingCatalogRepositoryPort {

    private final TrainingCatalogJpaRepository jpaRepository;

    @Override
    public TrainingCatalog save(TrainingCatalog catalog) {
        return toDomain(jpaRepository.save(toEntity(catalog)));
    }

    @Override
    public Optional<TrainingCatalog> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<TrainingCatalog> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<TrainingCatalog> findByFilialeId(UUID filialeId, TrainingType type, int page, int size) {
        Page<TrainingCatalogJpaEntity> result = jpaRepository.findByFilialeId(filialeId, type, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private TrainingCatalog toDomain(TrainingCatalogJpaEntity e) {
        return TrainingCatalog.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .type(e.getType())
                .durationHours(e.getDurationHours())
                .cost(e.getCost())
                .provider(e.getProvider())
                .filialeId(e.getFilialeId())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private TrainingCatalogJpaEntity toEntity(TrainingCatalog c) {
        return TrainingCatalogJpaEntity.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .type(c.getType())
                .durationHours(c.getDurationHours())
                .cost(c.getCost())
                .provider(c.getProvider())
                .filialeId(c.getFilialeId())
                .active(c.isActive())
                .build();
    }
}
