package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.domain.model.TrainingEnrollment;
import com.menko.rh.domain.port.out.TrainingEnrollmentRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.TrainingEnrollmentJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TrainingEnrollmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingEnrollmentRepositoryAdapter implements TrainingEnrollmentRepositoryPort {

    private final TrainingEnrollmentJpaRepository jpaRepository;

    @Override
    public TrainingEnrollment save(TrainingEnrollment enrollment) {
        return toDomain(jpaRepository.save(toEntity(enrollment)));
    }

    @Override
    public Optional<TrainingEnrollment> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<TrainingEnrollment> findBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId) {
        return jpaRepository.findBySessionIdAndEmployeeId(sessionId, employeeId).map(this::toDomain);
    }

    @Override
    public PagedResult<TrainingEnrollment> findByEmployee(UUID employeeId, UUID filialeId,
                                                          EnrollmentStatus status, int page, int size) {
        Page<TrainingEnrollmentJpaEntity> result =
                jpaRepository.findByEmployee(employeeId, filialeId, status, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public PagedResult<TrainingEnrollment> findBySession(UUID sessionId, int page, int size) {
        Page<TrainingEnrollmentJpaEntity> result =
                jpaRepository.findBySessionIdOrderByCreatedAtAsc(sessionId, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean existsBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId) {
        return jpaRepository.existsBySessionIdAndEmployeeId(sessionId, employeeId);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private TrainingEnrollment toDomain(TrainingEnrollmentJpaEntity e) {
        return TrainingEnrollment.builder()
                .id(e.getId())
                .sessionId(e.getSessionId())
                .employeeId(e.getEmployeeId())
                .status(e.getStatus())
                .completionDate(e.getCompletionDate())
                .score(e.getScore())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private TrainingEnrollmentJpaEntity toEntity(TrainingEnrollment e) {
        return TrainingEnrollmentJpaEntity.builder()
                .id(e.getId())
                .sessionId(e.getSessionId())
                .employeeId(e.getEmployeeId())
                .status(e.getStatus())
                .completionDate(e.getCompletionDate())
                .score(e.getScore())
                .build();
    }
}
