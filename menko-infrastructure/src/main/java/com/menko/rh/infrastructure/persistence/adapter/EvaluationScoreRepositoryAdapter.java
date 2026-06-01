package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EvaluationScore;
import com.menko.rh.domain.port.out.EvaluationScoreRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.EvaluationScoreJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EvaluationScoreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EvaluationScoreRepositoryAdapter implements EvaluationScoreRepositoryPort {

    private final EvaluationScoreJpaRepository jpaRepository;

    @Override
    public EvaluationScore save(EvaluationScore score) {
        return toDomain(jpaRepository.save(toEntity(score)));
    }

    @Override
    public List<EvaluationScore> saveAll(List<EvaluationScore> scores) {
        return jpaRepository.saveAll(scores.stream().map(this::toEntity).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<EvaluationScore> findByEvaluationId(UUID evaluationId) {
        return jpaRepository.findByEvaluationId(evaluationId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteByEvaluationId(UUID evaluationId) {
        jpaRepository.deleteByEvaluationId(evaluationId);
    }

    private EvaluationScore toDomain(EvaluationScoreJpaEntity e) {
        return EvaluationScore.builder()
                .id(e.getId())
                .evaluationId(e.getEvaluationId())
                .criteriaId(e.getCriteriaId())
                .score(e.getScore())
                .comment(e.getComment())
                .build();
    }

    private EvaluationScoreJpaEntity toEntity(EvaluationScore s) {
        return EvaluationScoreJpaEntity.builder()
                .id(s.getId())
                .evaluationId(s.getEvaluationId())
                .criteriaId(s.getCriteriaId())
                .score(s.getScore())
                .comment(s.getComment())
                .build();
    }
}
