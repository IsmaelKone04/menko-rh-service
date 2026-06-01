package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.JobPostingStatus;
import com.menko.rh.infrastructure.persistence.entity.JobPostingJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface JobPostingJpaRepository extends JpaRepository<JobPostingJpaEntity, UUID> {

    Optional<JobPostingJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("""
        SELECT j FROM JobPostingJpaEntity j
        WHERE j.filialeId = :filialeId
          AND (:departmentId IS NULL OR j.departmentId = :departmentId)
          AND (:contractType IS NULL OR j.contractType = :contractType)
          AND (:status IS NULL OR j.status = :status)
          AND (:search IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY j.createdAt DESC
        """)
    Page<JobPostingJpaEntity> findByFiliale(@Param("filialeId") UUID filialeId,
                                            @Param("departmentId") UUID departmentId,
                                            @Param("contractType") ContractType contractType,
                                            @Param("status") JobPostingStatus status,
                                            @Param("search") String search,
                                            Pageable pageable);
}
