package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.model.EvaluationTemplate;
import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface EvaluationTemplateUseCase {

    record CreateTemplateCommand(
            String         name,
            String         description,
            EvaluationType type,
            UUID           filialeId,
            UUID           createdBy
    ) {}

    record UpdateTemplateCommand(
            String name,
            String description
    ) {}

    record AddCriteriaCommand(
            String     name,
            String     description,
            BigDecimal weight,
            int        maxScore
    ) {}

    EvaluationTemplate createTemplate(CreateTemplateCommand command);

    EvaluationTemplate updateTemplate(UUID id, UUID filialeId, UpdateTemplateCommand command);

    EvaluationTemplate getById(UUID id, UUID filialeId);

    PagedResult<EvaluationTemplate> listByFiliale(UUID filialeId, int page, int size);

    List<EvaluationTemplate> listActiveByFiliale(UUID filialeId);

    void deactivateTemplate(UUID id, UUID filialeId);

    EvaluationCriteria addCriteria(UUID templateId, UUID filialeId, AddCriteriaCommand command);

    void removeCriteria(UUID templateId, UUID criteriaId, UUID filialeId);
}
