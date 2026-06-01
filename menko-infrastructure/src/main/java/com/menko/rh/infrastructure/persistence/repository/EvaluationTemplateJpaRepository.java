package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.infrastructure.persistence.entity.EvaluationTemplateJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationTemplateJpaRepository extends JpaRepository<EvaluationTemplateJpaEntity, UUID> {

    Optional<EvaluationTemplateJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    Page<EvaluationTemplateJpaEntity> findByFilialeId(UUID filialeId, Pageable pageable);

    Page<EvaluationTemplateJpaEntity> findByFilialeIdAndActiveTrue(UUID filialeId, Pageable pageable);

    List<EvaluationTemplateJpaEntity> findByFilialeIdAndActiveTrue(UUID filialeId);

    List<EvaluationTemplateJpaEntity> findByFilialeIdAndType(UUID filialeId, EvaluationType type);
}
