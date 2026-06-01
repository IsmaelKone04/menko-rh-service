package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EvaluationAlreadyCompletedException;
import com.menko.rh.domain.exception.EvaluationNotFoundException;
import com.menko.rh.domain.exception.EvaluationTemplateNotFoundException;
import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.model.Evaluation;
import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.model.EvaluationScore;
import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.port.in.EvaluationUseCase;
import com.menko.rh.domain.port.out.EvaluationCriteriaRepositoryPort;
import com.menko.rh.domain.port.out.EvaluationRepositoryPort;
import com.menko.rh.domain.port.out.EvaluationScoreRepositoryPort;
import com.menko.rh.domain.port.out.EvaluationTemplateRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationUseCaseImpl implements EvaluationUseCase {

    private final EvaluationRepositoryPort      evaluationRepository;
    private final EvaluationScoreRepositoryPort scoreRepository;
    private final EvaluationTemplateRepositoryPort templateRepository;
    private final EvaluationCriteriaRepositoryPort criteriaRepository;

    @Override
    @Transactional
    public Evaluation createEvaluation(CreateEvaluationCommand command) {
        templateRepository.findByIdAndFilialeId(command.templateId(), command.filialeId())
                .orElseThrow(() -> new EvaluationTemplateNotFoundException(command.templateId()));

        LocalDateTime now = LocalDateTime.now();
        Evaluation evaluation = evaluationRepository.save(Evaluation.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .templateId(command.templateId())
                .filialeId(command.filialeId())
                .evaluatorId(command.evaluatorId())
                .periodStart(command.periodStart())
                .periodEnd(command.periodEnd())
                .type(command.type())
                .status(EvaluationStatus.DRAFT)
                .scores(List.of())
                .createdAt(now)
                .updatedAt(now)
                .build());

        log.info("Évaluation créée : id={}, employeeId={}, type={}", evaluation.getId(), command.employeeId(), command.type());
        return evaluation;
    }

    @Override
    @Transactional
    public Evaluation submitScores(UUID id, UUID filialeId, SubmitEvaluationCommand command) {
        Evaluation evaluation = findInFiliale(id, filialeId);

        if (evaluation.getStatus() == EvaluationStatus.COMPLETED) {
            throw new EvaluationAlreadyCompletedException(id);
        }
        if (evaluation.getStatus() != EvaluationStatus.DRAFT && evaluation.getStatus() != EvaluationStatus.IN_PROGRESS) {
            throw new InvalidEvaluationStatusException(evaluation.getStatus().name(), EvaluationStatus.MANAGER_REVIEW.name());
        }

        scoreRepository.deleteByEvaluationId(id);

        List<EvaluationScore> scores = command.scores().stream()
                .map(entry -> EvaluationScore.builder()
                        .id(UUID.randomUUID())
                        .evaluationId(id)
                        .criteriaId(entry.criteriaId())
                        .score(entry.score())
                        .comment(entry.comment())
                        .build())
                .toList();
        scoreRepository.saveAll(scores);

        List<EvaluationCriteria> criteria = criteriaRepository.findByTemplateId(evaluation.getTemplateId());
        BigDecimal overallScore = computeWeightedScore(scores, criteria);

        Evaluation updated = evaluationRepository.save(evaluation.toBuilder()
                .status(EvaluationStatus.MANAGER_REVIEW)
                .overallScore(overallScore)
                .managerComment(command.generalComment())
                .submittedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .scores(scores)
                .build());

        log.info("Scores soumis pour évaluation {} : score global={}", id, overallScore);
        return updated;
    }

    @Override
    @Transactional
    public Evaluation validateByManager(UUID id, UUID filialeId, UUID managerId, String comment) {
        Evaluation evaluation = findInFiliale(id, filialeId);
        if (evaluation.getStatus() != EvaluationStatus.MANAGER_REVIEW) {
            throw new InvalidEvaluationStatusException(evaluation.getStatus().name(), EvaluationStatus.RH_REVIEW.name());
        }
        return evaluationRepository.save(evaluation.toBuilder()
                .status(EvaluationStatus.RH_REVIEW)
                .managerComment(comment)
                .managerValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public Evaluation validateByRH(UUID id, UUID filialeId, UUID rhId, String comment) {
        Evaluation evaluation = findInFiliale(id, filialeId);
        if (evaluation.getStatus() != EvaluationStatus.RH_REVIEW) {
            throw new InvalidEvaluationStatusException(evaluation.getStatus().name(), EvaluationStatus.COMPLETED.name());
        }
        return evaluationRepository.save(evaluation.toBuilder()
                .status(EvaluationStatus.COMPLETED)
                .rhComment(comment)
                .rhValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public Evaluation complete(UUID id, UUID filialeId) {
        Evaluation evaluation = findInFiliale(id, filialeId);
        if (evaluation.getStatus() == EvaluationStatus.COMPLETED) {
            throw new EvaluationAlreadyCompletedException(id);
        }
        return evaluationRepository.save(evaluation.toBuilder()
                .status(EvaluationStatus.COMPLETED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Evaluation getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Evaluation> listByEmployee(UUID employeeId, UUID filialeId,
                                                  EvaluationFilter filter, int page, int size) {
        return evaluationRepository.findByEmployee(
                employeeId, filialeId,
                filter.type(), filter.status(),
                filter.periodStart(), filter.periodEnd(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Evaluation> listByFiliale(UUID filialeId,
                                                 EvaluationFilter filter, int page, int size) {
        return evaluationRepository.findByFiliale(
                filialeId,
                filter.type(), filter.status(),
                filter.periodStart(), filter.periodEnd(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Evaluation> listPendingForEvaluator(UUID evaluatorId, UUID filialeId,
                                                           int page, int size) {
        return evaluationRepository.findPendingForEvaluator(evaluatorId, filialeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluationScore> getScores(UUID evaluationId, UUID filialeId) {
        findInFiliale(evaluationId, filialeId);
        return scoreRepository.findByEvaluationId(evaluationId);
    }

    private Evaluation findInFiliale(UUID id, UUID filialeId) {
        return evaluationRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new EvaluationNotFoundException(id));
    }

    private BigDecimal computeWeightedScore(List<EvaluationScore> scores, List<EvaluationCriteria> criteria) {
        if (criteria.isEmpty() || scores.isEmpty()) return BigDecimal.ZERO;
        BigDecimal totalWeight = criteria.stream()
                .map(EvaluationCriteria::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        BigDecimal weightedSum = scores.stream()
                .map(s -> criteria.stream()
                        .filter(c -> c.getId().equals(s.getCriteriaId()))
                        .findFirst()
                        .map(c -> s.getScore().multiply(c.getWeight()))
                        .orElse(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return weightedSum.divide(totalWeight, 2, RoundingMode.HALF_UP);
    }
}
