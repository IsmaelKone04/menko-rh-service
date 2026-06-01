package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EvaluationScore;

import java.util.List;
import java.util.UUID;

public interface EvaluationScoreRepositoryPort {

    EvaluationScore save(EvaluationScore score);

    List<EvaluationScore> saveAll(List<EvaluationScore> scores);

    List<EvaluationScore> findByEvaluationId(UUID evaluationId);

    void deleteByEvaluationId(UUID evaluationId);
}
