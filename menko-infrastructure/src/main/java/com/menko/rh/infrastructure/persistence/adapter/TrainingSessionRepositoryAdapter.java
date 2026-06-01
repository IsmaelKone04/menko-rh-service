package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.TrainingSession;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.port.out.TrainingSessionRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.TrainingSessionJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TrainingSessionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingSessionRepositoryAdapter implements TrainingSessionRepositoryPort {

    private final TrainingSessionJpaRepository jpaRepository;

    @Override
    public TrainingSession save(TrainingSession session) {
        return toDomain(jpaRepository.save(toEntity(session)));
    }

    @Override
    public Optional<TrainingSession> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<TrainingSession> findByIdAndCatalogFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndCatalogFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<TrainingSession> findByCatalogId(UUID catalogId, TrainingSessionStatus status, int page, int size) {
        Page<TrainingSessionJpaEntity> result = jpaRepository.findByCatalogId(catalogId, status, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public PagedResult<TrainingSession> findUpcomingByFilialeId(UUID filialeId, LocalDate from, int page, int size) {
        Page<TrainingSessionJpaEntity> result = jpaRepository.findUpcomingByFilialeId(filialeId, from, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public int countEnrollments(UUID sessionId) {
        return jpaRepository.countActiveEnrollments(sessionId);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private TrainingSession toDomain(TrainingSessionJpaEntity e) {
        return TrainingSession.builder()
                .id(e.getId())
                .catalogId(e.getCatalogId())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .location(e.getLocation())
                .maxParticipants(e.getMaxParticipants())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private TrainingSessionJpaEntity toEntity(TrainingSession s) {
        return TrainingSessionJpaEntity.builder()
                .id(s.getId())
                .catalogId(s.getCatalogId())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())
                .location(s.getLocation())
                .maxParticipants(s.getMaxParticipants())
                .status(s.getStatus())
                .build();
    }
}
