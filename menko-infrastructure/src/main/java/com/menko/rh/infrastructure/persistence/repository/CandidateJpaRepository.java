package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.CandidateSource;
import com.menko.rh.domain.model.CandidateStatus;
import com.menko.rh.infrastructure.persistence.entity.CandidateJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CandidateJpaRepository extends JpaRepository<CandidateJpaEntity, UUID> {

    Optional<CandidateJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);
    Optional<CandidateJpaEntity> findByEmailAndFilialeId(String email, UUID filialeId);

    @Query("""
        SELECT c FROM CandidateJpaEntity c
        WHERE c.filialeId = :filialeId
          AND (:jobPostingId IS NULL OR c.jobPostingId = :jobPostingId)
          AND (:status IS NULL OR c.status = :status)
          AND (:source IS NULL OR c.source = :source)
          AND (:inTalentPool IS NULL OR c.inTalentPool = :inTalentPool)
          AND (:search IS NULL
               OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.lastName)  LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email)     LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY c.createdAt DESC
        """)
    Page<CandidateJpaEntity> findByFiliale(@Param("filialeId") UUID filialeId,
                                           @Param("jobPostingId") UUID jobPostingId,
                                           @Param("status") CandidateStatus status,
                                           @Param("source") CandidateSource source,
                                           @Param("inTalentPool") Boolean inTalentPool,
                                           @Param("search") String search,
                                           Pageable pageable);
}
