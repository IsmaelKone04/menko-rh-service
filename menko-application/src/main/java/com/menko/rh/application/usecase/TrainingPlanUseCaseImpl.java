package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateTrainingPlanException;
import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.exception.TrainingCatalogNotFoundException;
import com.menko.rh.domain.exception.TrainingPlanNotFoundException;
import com.menko.rh.domain.model.TrainingPlan;
import com.menko.rh.domain.model.TrainingPlanItem;
import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.domain.port.in.TrainingPlanUseCase;
import com.menko.rh.domain.port.out.TrainingCatalogRepositoryPort;
import com.menko.rh.domain.port.out.TrainingPlanItemRepositoryPort;
import com.menko.rh.domain.port.out.TrainingPlanRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingPlanUseCaseImpl implements TrainingPlanUseCase {

    private final TrainingPlanRepositoryPort     planRepository;
    private final TrainingPlanItemRepositoryPort itemRepository;
    private final TrainingCatalogRepositoryPort  catalogRepository;

    @Override
    @Transactional
    public TrainingPlan createPlan(CreatePlanCommand command) {
        if (planRepository.existsByFilialeIdAndYear(command.filialeId(), command.year())) {
            throw new DuplicateTrainingPlanException(command.filialeId(), command.year());
        }
        LocalDateTime now = LocalDateTime.now();
        TrainingPlan plan = planRepository.save(TrainingPlan.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .year(command.year())
                .budget(command.budget())
                .status(TrainingPlanStatus.DRAFT)
                .items(List.of())
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Plan de formation créé : id={}, filiale={}, année={}", plan.getId(), command.filialeId(), command.year());
        return plan;
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingPlan getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingPlan> listByFiliale(UUID filialeId, TrainingPlanStatus status, int page, int size) {
        return planRepository.findByFilialeId(filialeId, status, page, size);
    }

    @Override
    @Transactional
    public TrainingPlanItem addItem(UUID planId, UUID filialeId, AddPlanItemCommand command) {
        TrainingPlan plan = findInFiliale(planId, filialeId);
        if (plan.getStatus() != TrainingPlanStatus.DRAFT) {
            throw new InvalidEvaluationStatusException(plan.getStatus().name(), TrainingPlanStatus.DRAFT.name());
        }
        catalogRepository.findByIdAndFilialeId(command.catalogId(), filialeId)
                .orElseThrow(() -> new TrainingCatalogNotFoundException(command.catalogId()));

        TrainingPlanItem item = itemRepository.save(TrainingPlanItem.builder()
                .id(UUID.randomUUID())
                .planId(planId)
                .catalogId(command.catalogId())
                .plannedSessions(command.plannedSessions())
                .allocatedBudget(command.allocatedBudget())
                .build());
        log.info("Item ajouté au plan {} : catalogId={}", planId, command.catalogId());
        return item;
    }

    @Override
    @Transactional
    public void removeItem(UUID planId, UUID itemId, UUID filialeId) {
        TrainingPlan plan = findInFiliale(planId, filialeId);
        if (plan.getStatus() != TrainingPlanStatus.DRAFT) {
            throw new InvalidEvaluationStatusException(plan.getStatus().name(), TrainingPlanStatus.DRAFT.name());
        }
        itemRepository.deleteById(itemId);
        log.info("Item {} supprimé du plan {}", itemId, planId);
    }

    @Override
    @Transactional
    public TrainingPlan approvePlan(UUID id, UUID filialeId, UUID approvedBy) {
        TrainingPlan plan = findInFiliale(id, filialeId);
        if (plan.getStatus() != TrainingPlanStatus.DRAFT) {
            throw new InvalidEvaluationStatusException(plan.getStatus().name(), TrainingPlanStatus.APPROVED.name());
        }
        LocalDateTime now = LocalDateTime.now();
        TrainingPlan approved = planRepository.save(plan.toBuilder()
                .status(TrainingPlanStatus.APPROVED)
                .approvedBy(approvedBy)
                .approvedAt(now)
                .updatedAt(now)
                .build());
        log.info("Plan de formation approuvé : id={}, approvedBy={}", id, approvedBy);
        return approved;
    }

    @Override
    @Transactional
    public TrainingPlan closePlan(UUID id, UUID filialeId) {
        TrainingPlan plan = findInFiliale(id, filialeId);
        if (plan.getStatus() == TrainingPlanStatus.CLOSED) {
            throw new InvalidEvaluationStatusException(plan.getStatus().name(), "DRAFT/APPROVED");
        }
        TrainingPlan closed = planRepository.save(plan.toBuilder()
                .status(TrainingPlanStatus.CLOSED)
                .updatedAt(LocalDateTime.now())
                .build());
        log.info("Plan de formation clôturé : id={}", id);
        return closed;
    }

    private TrainingPlan findInFiliale(UUID id, UUID filialeId) {
        return planRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new TrainingPlanNotFoundException(id));
    }
}
