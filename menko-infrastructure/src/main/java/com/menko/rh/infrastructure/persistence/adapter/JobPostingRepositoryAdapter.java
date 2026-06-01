package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.out.JobPostingRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.JobPostingJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.JobPostingJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JobPostingRepositoryAdapter implements JobPostingRepository {

    private final JobPostingJpaRepository jpaRepository;

    @Override
    public JobPosting save(JobPosting posting) {
        return toDomain(jpaRepository.save(toEntity(posting)));
    }

    @Override
    public Optional<JobPosting> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<JobPosting> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<JobPosting> findByFilialeId(UUID filialeId, UUID departmentId, ContractType contractType,
                                                    JobPostingStatus status, String search, int page, int size) {
        Page<JobPostingJpaEntity> result = jpaRepository.findByFiliale(
                filialeId, departmentId, contractType, status, search, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    private JobPosting toDomain(JobPostingJpaEntity e) {
        return JobPosting.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .positionId(e.getPositionId())
                .title(e.getTitle())
                .description(e.getDescription())
                .requirements(e.getRequirements())
                .contractType(e.getContractType())
                .status(e.getStatus())
                .publishedAt(e.getPublishedAt())
                .closedAt(e.getClosedAt())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private JobPostingJpaEntity toEntity(JobPosting p) {
        return JobPostingJpaEntity.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .departmentId(p.getDepartmentId())
                .positionId(p.getPositionId())
                .title(p.getTitle())
                .description(p.getDescription())
                .requirements(p.getRequirements())
                .contractType(p.getContractType())
                .status(p.getStatus())
                .publishedAt(p.getPublishedAt())
                .closedAt(p.getClosedAt())
                .createdBy(p.getCreatedBy())
                .build();
    }
}
