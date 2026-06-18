package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Evaluation;
import com.menko.rh.domain.model.EvaluationScore;
import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.domain.port.out.EvaluationRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.EvaluationJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.EvaluationScoreJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EvaluationJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.EvaluationScoreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EvaluationRepositoryAdapter implements EvaluationRepositoryPort {

    private final EvaluationJpaRepository  evaluationRepository;
    private final EvaluationScoreJpaRepository scoreRepository;

    @Override
    public Evaluation save(Evaluation evaluation) {
        return toDomain(evaluationRepository.save(toEntity(evaluation)));
    }

    @Override
    public Optional<Evaluation> findById(UUID id) {
        return evaluationRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Evaluation> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return evaluationRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<Evaluation> findByEmployee(UUID employeeId, UUID filialeId,
                                                   EvaluationType type, EvaluationStatus status,
                                                   LocalDate periodStart, LocalDate periodEnd,
                                                   int page, int size) {
        Page<EvaluationJpaEntity> result = evaluationRepository.findByFiliale(
                filialeId, employeeId, status, type, periodStart, periodEnd, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public PagedResult<Evaluation> findByFiliale(UUID filialeId,
                                                  EvaluationType type, EvaluationStatus status,
                                                  LocalDate periodStart, LocalDate periodEnd,
                                                  int page, int size) {
        Page<EvaluationJpaEntity> result = evaluationRepository.findByFiliale(
                filialeId, null, status, type, periodStart, periodEnd, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public PagedResult<Evaluation> findPendingForEvaluator(UUID evaluatorId, UUID filialeId, int page, int size) {
        Page<EvaluationJpaEntity> result =
                evaluationRepository.findPendingForEvaluator(evaluatorId, filialeId, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean existsById(UUID id) {
        return evaluationRepository.existsById(id);
    }

    private Evaluation toDomain(EvaluationJpaEntity e) {
        List<EvaluationScore> scores = scoreRepository.findByEvaluationId(e.getId())
                .stream().map(this::scoreToDomain).toList();
        return Evaluation.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .templateId(e.getTemplateId())
                .filialeId(e.getFilialeId())
                .evaluatorId(e.getEvaluatorId())
                .periodStart(e.getPeriodStart())
                .periodEnd(e.getPeriodEnd())
                .type(e.getType())
                .status(e.getStatus())
                .overallScore(e.getOverallScore())
                .managerComment(e.getManagerComment())
                .rhComment(e.getRhComment())
                .remarks(e.getRemarks())
                .recommendations(e.getRecommendations())
                .scores(scores)
                .submittedAt(e.getSubmittedAt())
                .managerValidatedAt(e.getManagerValidatedAt())
                .rhValidatedAt(e.getRhValidatedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private EvaluationJpaEntity toEntity(Evaluation ev) {
        return EvaluationJpaEntity.builder()
                .id(ev.getId())
                .employeeId(ev.getEmployeeId())
                .templateId(ev.getTemplateId())
                .filialeId(ev.getFilialeId())
                .evaluatorId(ev.getEvaluatorId())
                .periodStart(ev.getPeriodStart())
                .periodEnd(ev.getPeriodEnd())
                .type(ev.getType())
                .status(ev.getStatus())
                .overallScore(ev.getOverallScore())
                .managerComment(ev.getManagerComment())
                .rhComment(ev.getRhComment())
                .remarks(ev.getRemarks())
                .recommendations(ev.getRecommendations())
                .submittedAt(ev.getSubmittedAt())
                .managerValidatedAt(ev.getManagerValidatedAt())
                .rhValidatedAt(ev.getRhValidatedAt())
                .build();
    }

    private EvaluationScore scoreToDomain(EvaluationScoreJpaEntity e) {
        return EvaluationScore.builder()
                .id(e.getId())
                .evaluationId(e.getEvaluationId())
                .criteriaId(e.getCriteriaId())
                .score(e.getScore())
                .comment(e.getComment())
                .build();
    }
}
