package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.infrastructure.persistence.entity.TrainingCatalogJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TrainingCatalogJpaRepository extends JpaRepository<TrainingCatalogJpaEntity, UUID> {

    Optional<TrainingCatalogJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    @Query("SELECT c FROM TrainingCatalogJpaEntity c " +
           "WHERE c.filialeId = :filialeId " +
           "AND (:type IS NULL OR c.type = :type) " +
           "ORDER BY c.title ASC")
    Page<TrainingCatalogJpaEntity> findByFilialeId(
            @Param("filialeId") UUID filialeId,
            @Param("type") TrainingType type,
            Pageable pageable);
}
