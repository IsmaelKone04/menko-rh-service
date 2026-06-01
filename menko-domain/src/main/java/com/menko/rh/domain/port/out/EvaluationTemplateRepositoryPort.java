package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EvaluationTemplate;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationTemplateRepositoryPort {

    EvaluationTemplate save(EvaluationTemplate template);

    Optional<EvaluationTemplate> findById(UUID id);

    Optional<EvaluationTemplate> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<EvaluationTemplate> findByFilialeId(UUID filialeId, int page, int size);

    List<EvaluationTemplate> findActiveByFilialeId(UUID filialeId);

    boolean existsById(UUID id);
}
