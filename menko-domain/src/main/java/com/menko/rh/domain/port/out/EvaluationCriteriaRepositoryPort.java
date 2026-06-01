package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EvaluationCriteria;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationCriteriaRepositoryPort {

    EvaluationCriteria save(EvaluationCriteria criteria);

    Optional<EvaluationCriteria> findById(UUID id);

    List<EvaluationCriteria> findByTemplateId(UUID templateId);

    void deleteById(UUID id);

    void deleteByTemplateId(UUID templateId);
}
