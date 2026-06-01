package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.model.EvaluationTemplate;
import com.menko.rh.domain.port.out.EvaluationTemplateRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.EvaluationCriteriaJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.EvaluationTemplateJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EvaluationCriteriaJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.EvaluationTemplateJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EvaluationTemplateRepositoryAdapter implements EvaluationTemplateRepositoryPort {

    private final EvaluationTemplateJpaRepository templateRepository;
    private final EvaluationCriteriaJpaRepository criteriaRepository;

    @Override
    public EvaluationTemplate save(EvaluationTemplate template) {
        return toDomain(templateRepository.save(toEntity(template)));
    }

    @Override
    public Optional<EvaluationTemplate> findById(UUID id) {
        return templateRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<EvaluationTemplate> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return templateRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<EvaluationTemplate> findByFilialeId(UUID filialeId, int page, int size) {
        Page<EvaluationTemplateJpaEntity> result =
                templateRepository.findByFilialeId(filialeId, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public List<EvaluationTemplate> findActiveByFilialeId(UUID filialeId) {
        return templateRepository.findByFilialeIdAndActiveTrue(filialeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return templateRepository.existsById(id);
    }

    private EvaluationTemplate toDomain(EvaluationTemplateJpaEntity e) {
        List<EvaluationCriteria> criteria = criteriaRepository
                .findByTemplateIdOrderByDisplayOrderAsc(e.getId())
                .stream().map(this::criteriaToDomain).toList();
        return EvaluationTemplate.builder()
                .id(e.getId())
                .name(e.getName())
                .type(e.getType())
                .filialeId(e.getFilialeId())
                .active(e.isActive())
                .criteria(criteria)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private EvaluationTemplateJpaEntity toEntity(EvaluationTemplate t) {
        return EvaluationTemplateJpaEntity.builder()
                .id(t.getId())
                .name(t.getName())
                .type(t.getType())
                .filialeId(t.getFilialeId())
                .active(t.isActive())
                .build();
    }

    private EvaluationCriteria criteriaToDomain(EvaluationCriteriaJpaEntity e) {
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
}
