package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.JobPosting;
import com.menko.rh.domain.model.JobPostingStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.UUID;

public interface JobPostingUseCase {

    record CreateJobPostingCommand(
            UUID filialeId,
            UUID departmentId,
            UUID positionId,
            String title,
            String description,
            String requirements,
            ContractType contractType,
            UUID createdBy) {}

    record UpdateJobPostingCommand(
            String title,
            String description,
            String requirements,
            ContractType contractType) {}

    record JobPostingFilter(
            UUID departmentId,
            ContractType contractType,
            JobPostingStatus status,
            String search) {}

    JobPosting createJobPosting(CreateJobPostingCommand command);
    JobPosting updateJobPosting(UUID id, UUID filialeId, UpdateJobPostingCommand command);
    JobPosting publish(UUID id, UUID filialeId);
    JobPosting close(UUID id, UUID filialeId);
    JobPosting cancel(UUID id, UUID filialeId);
    JobPosting getById(UUID id, UUID filialeId);
    PagedResult<JobPosting> listByFiliale(UUID filialeId, JobPostingFilter filter, int page, int size);
}
