package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EvaluationTemplateNotFoundException;
import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.model.EvaluationTemplate;
import com.menko.rh.domain.port.in.EvaluationTemplateUseCase;
import com.menko.rh.domain.port.out.EvaluationCriteriaRepositoryPort;
import com.menko.rh.domain.port.out.EvaluationTemplateRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationTemplateUseCaseImpl implements EvaluationTemplateUseCase {

    private final EvaluationTemplateRepositoryPort templateRepository;
    private final EvaluationCriteriaRepositoryPort criteriaRepository;

    @Override
    @Transactional
    public EvaluationTemplate createTemplate(CreateTemplateCommand command) {
        LocalDateTime now = LocalDateTime.now();
        EvaluationTemplate template = templateRepository.save(EvaluationTemplate.builder()
                .id(UUID.randomUUID())
                .name(command.name())
                .type(command.type())
                .filialeId(command.filialeId())
                .active(true)
                .criteria(List.of())
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Template évaluation créé : id={}, name={}, filiale={}", template.getId(), command.name(), command.filialeId());
        return template;
    }

    @Override
    @Transactional
    public EvaluationTemplate updateTemplate(UUID id, UUID filialeId, UpdateTemplateCommand command) {
        EvaluationTemplate template = findInFiliale(id, filialeId);
        return templateRepository.save(template.toBuilder()
                .name(command.name())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public EvaluationTemplate getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<EvaluationTemplate> listByFiliale(UUID filialeId, int page, int size) {
        return templateRepository.findByFilialeId(filialeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluationTemplate> listActiveByFiliale(UUID filialeId) {
        return templateRepository.findActiveByFilialeId(filialeId);
    }

    @Override
    @Transactional
    public void deactivateTemplate(UUID id, UUID filialeId) {
        EvaluationTemplate template = findInFiliale(id, filialeId);
        templateRepository.save(template.toBuilder()
                .active(false)
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Template évaluation désactivé : id={}", id);
    }

    @Override
    @Transactional
    public EvaluationCriteria addCriteria(UUID templateId, UUID filialeId, AddCriteriaCommand command) {
        findInFiliale(templateId, filialeId);
        int displayOrder = criteriaRepository.findByTemplateId(templateId).size() + 1;
        EvaluationCriteria criteria = criteriaRepository.save(EvaluationCriteria.builder()
                .id(UUID.randomUUID())
                .templateId(templateId)
                .name(command.name())
                .description(command.description())
                .maxScore(BigDecimal.valueOf(command.maxScore()))
                .weight(command.weight())
                .displayOrder(displayOrder)
                .build());
        log.info("Critère ajouté au template {} : {}", templateId, command.name());
        return criteria;
    }

    @Override
    @Transactional
    public void removeCriteria(UUID templateId, UUID criteriaId, UUID filialeId) {
        findInFiliale(templateId, filialeId);
        criteriaRepository.deleteById(criteriaId);
        log.info("Critère {} supprimé du template {}", criteriaId, templateId);
    }

    private EvaluationTemplate findInFiliale(UUID id, UUID filialeId) {
        return templateRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new EvaluationTemplateNotFoundException(id));
    }
}
