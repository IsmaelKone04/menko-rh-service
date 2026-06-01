package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import com.menko.rh.infrastructure.persistence.entity.MedicalVisitJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MedicalVisitJpaRepository extends JpaRepository<MedicalVisitJpaEntity, UUID> {
    List<MedicalVisitJpaEntity> findByEmployeeIdAndFilialeId(UUID employeeId, UUID filialeId);

    @Query("""
           SELECT v FROM MedicalVisitJpaEntity v
           WHERE v.filialeId = :filialeId
           AND (:employeeId IS NULL OR v.employeeId = :employeeId)
           AND (:visitType IS NULL OR v.visitType = :visitType)
           AND (:result IS NULL OR v.result = :result)
           """)
    Page<MedicalVisitJpaEntity> findByFilter(
            UUID filialeId, UUID employeeId,
            MedicalVisitType visitType, MedicalVisitResult result,
            Pageable pageable);

    @Query("SELECT v FROM MedicalVisitJpaEntity v WHERE v.filialeId = :filialeId AND v.nextVisitDate <= :before AND v.nextVisitDate IS NOT NULL ORDER BY v.nextVisitDate")
    List<MedicalVisitJpaEntity> findExpiring(UUID filialeId, LocalDate before);
}
