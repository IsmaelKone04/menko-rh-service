package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.port.out.EvaluationCriteriaRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.EvaluationCriteriaJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EvaluationCriteriaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EvaluationCriteriaRepositoryAdapter implements EvaluationCriteriaRepositoryPort {

    private final EvaluationCriteriaJpaRepository criteriaRepository;

    @Override
    public EvaluationCriteria save(EvaluationCriteria criteria) {
        return toDomain(criteriaRepository.save(toEntity(criteria)));
    }

    @Override
    public Optional<EvaluationCriteria> findById(UUID id) {
        return criteriaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<EvaluationCriteria> findByTemplateId(UUID templateId) {
        return criteriaRepository.findByTemplateIdOrderByDisplayOrderAsc(templateId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        criteriaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByTemplateId(UUID templateId) {
        criteriaRepository.deleteByTemplateId(templateId);
    }

    private EvaluationCriteria toDomain(EvaluationCriteriaJpaEntity e) {
        return EvaluationCriteria.builder()
                .id(e.getId())
                .templateId(e.getTemplateId())
                .name(e.getName())
                .description(e.getDescription())
                .maxScore(e.getMaxScore())
                .weight(e.getWeight())
                .displayOrder(e.getDisplayOrder())
                .build();
    }

    private EvaluationCriteriaJpaEntity toEntity(EvaluationCriteria c) {
        return EvaluationCriteriaJpaEntity.builder()
                .id(c.getId())
                .templateId(c.getTemplateId())
                .name(c.getName())
                .description(c.getDescription())
                .maxScore(c.getMaxScore())
                .weight(c.getWeight())
                .displayOrder(c.getDisplayOrder())
                .build();
    }
}
