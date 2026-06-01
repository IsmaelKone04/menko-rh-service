package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.InternshipStatus;
import com.menko.rh.infrastructure.persistence.entity.InternshipAgreementJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InternshipAgreementJpaRepository extends JpaRepository<InternshipAgreementJpaEntity, UUID> {

    Optional<InternshipAgreementJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("""
        SELECT i FROM InternshipAgreementJpaEntity i
        WHERE i.filialeId = :filialeId
          AND (:departmentId IS NULL OR i.departmentId = :departmentId)
          AND (:status IS NULL OR i.status = :status)
          AND (:companyTutorId IS NULL OR i.companyTutorId = :companyTutorId)
        ORDER BY i.startDate DESC
        """)
    Page<InternshipAgreementJpaEntity> findByFiliale(@Param("filialeId") UUID filialeId,
                                                     @Param("departmentId") UUID departmentId,
                                                     @Param("status") InternshipStatus status,
                                                     @Param("companyTutorId") UUID companyTutorId,
                                                     Pageable pageable);
}
