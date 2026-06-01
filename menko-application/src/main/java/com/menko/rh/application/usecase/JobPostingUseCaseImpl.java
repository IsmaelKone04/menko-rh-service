package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.JobPostingNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.JobPostingUseCase;
import com.menko.rh.domain.port.out.JobPostingRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobPostingUseCaseImpl implements JobPostingUseCase {

    private final JobPostingRepository repository;

    @Override
    public JobPosting createJobPosting(CreateJobPostingCommand cmd) {
        JobPosting posting = JobPosting.builder()
                .id(UUID.randomUUID())
                .filialeId(cmd.filialeId())
                .departmentId(cmd.departmentId())
                .positionId(cmd.positionId())
                .title(cmd.title())
                .description(cmd.description())
                .requirements(cmd.requirements())
                .contractType(cmd.contractType())
                .status(JobPostingStatus.DRAFT)
                .createdBy(cmd.createdBy())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return repository.save(posting);
    }

    @Override
    public JobPosting updateJobPosting(UUID id, UUID filialeId, UpdateJobPostingCommand cmd) {
        JobPosting existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .title(cmd.title())
                .description(cmd.description())
                .requirements(cmd.requirements())
                .contractType(cmd.contractType())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public JobPosting publish(UUID id, UUID filialeId) {
        JobPosting existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(JobPostingStatus.PUBLISHED)
                .publishedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public JobPosting close(UUID id, UUID filialeId) {
        JobPosting existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(JobPostingStatus.CLOSED)
                .closedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public JobPosting cancel(UUID id, UUID filialeId) {
        JobPosting existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(JobPostingStatus.CANCELLED)
                .closedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public JobPosting getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    public PagedResult<JobPosting> listByFiliale(UUID filialeId, JobPostingFilter filter, int page, int size) {
        return repository.findByFilialeId(filialeId, filter.departmentId(), filter.contractType(),
                filter.status(), filter.search(), page, size);
    }

    private JobPosting findOrThrow(UUID id, UUID filialeId) {
        return repository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new JobPostingNotFoundException(id.toString()));
    }
}
