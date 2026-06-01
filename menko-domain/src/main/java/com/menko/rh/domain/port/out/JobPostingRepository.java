package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.JobPosting;
import com.menko.rh.domain.model.JobPostingStatus;
import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface JobPostingRepository {

    JobPosting save(JobPosting jobPosting);
    Optional<JobPosting> findById(UUID id);
    Optional<JobPosting> findByIdAndFilialeId(UUID id, UUID filialeId);
    PagedResult<JobPosting> findByFilialeId(UUID filialeId, UUID departmentId, ContractType contractType,
                                             JobPostingStatus status, String search, int page, int size);
}
