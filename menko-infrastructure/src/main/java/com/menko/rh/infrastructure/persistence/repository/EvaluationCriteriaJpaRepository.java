package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.EvaluationCriteriaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EvaluationCriteriaJpaRepository extends JpaRepository<EvaluationCriteriaJpaEntity, UUID> {

    List<EvaluationCriteriaJpaEntity> findByTemplateIdOrderByDisplayOrderAsc(UUID templateId);

    void deleteByTemplateId(UUID templateId);
}
