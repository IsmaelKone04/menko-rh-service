package com.menko.rh;

import com.menko.rh.application.usecase.EvaluationUseCaseImpl;
import com.menko.rh.domain.exception.EvaluationAlreadyCompletedException;
import com.menko.rh.domain.exception.EvaluationNotFoundException;
import com.menko.rh.domain.exception.EvaluationTemplateNotFoundException;
import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EvaluationUseCase;
import com.menko.rh.domain.port.out.*;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — EvaluationUseCaseImpl")
class EvaluationUseCaseImplTest {

    @Mock private EvaluationRepositoryPort evaluationRepository;
    @Mock private EvaluationScoreRepositoryPort scoreRepository;
    @Mock private EvaluationTemplateRepositoryPort templateRepository;
    @Mock private EvaluationCriteriaRepositoryPort criteriaRepository;

    private EvaluationUseCaseImpl useCase;

    private final UUID evaluationId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID templateId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID evaluatorId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new EvaluationUseCaseImpl(evaluationRepository, scoreRepository, templateRepository, criteriaRepository);
    }

    @Test
    @DisplayName("createEvaluation — lève EvaluationTemplateNotFoundException si template introuvable")
    void createEvaluation_throwsWhenTemplateNotFound() {
        when(templateRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.createEvaluation(buildCreateCommand()))
                .isInstanceOf(EvaluationTemplateNotFoundException.class);
    }

    @Test
    @DisplayName("createEvaluation — crée en statut DRAFT quand template existe")
    void createEvaluation_createsWithStatusDraft() {
        when(templateRepository.findByIdAndFilialeId(templateId, filialeId))
                .thenReturn(Optional.of(buildTemplate()));
        when(evaluationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Evaluation result = useCase.createEvaluation(buildCreateCommand());

        assertThat(result.getStatus()).isEqualTo(EvaluationStatus.DRAFT);
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getEvaluatorId()).isEqualTo(evaluatorId);
    }

    @Test
    @DisplayName("submitScores — lève EvaluationNotFoundException si évaluation introuvable")
    void submitScores_throwsWhenNotFound() {
        when(evaluationRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new EvaluationUseCase.SubmitEvaluationCommand(List.of(), "Bon travail", evaluatorId);
        assertThatThrownBy(() -> useCase.submitScores(evaluationId, filialeId, command))
                .isInstanceOf(EvaluationNotFoundException.class);
    }

    @Test
    @DisplayName("submitScores — lève EvaluationAlreadyCompletedException si déjà complétée")
    void submitScores_throwsWhenAlreadyCompleted() {
        Evaluation completed = buildEvaluation(EvaluationStatus.COMPLETED);
        when(evaluationRepository.findByIdAndFilialeId(evaluationId, filialeId)).thenReturn(Optional.of(completed));

        var command = new EvaluationUseCase.SubmitEvaluationCommand(List.of(), null, evaluatorId);
        assertThatThrownBy(() -> useCase.submitScores(evaluationId, filialeId, command))
                .isInstanceOf(EvaluationAlreadyCompletedException.class);
    }

    @Test
    @DisplayName("submitScores — lève InvalidEvaluationStatusException si statut ni DRAFT ni IN_PROGRESS")
    void submitScores_throwsWhenInvalidStatus() {
        Evaluation evaluation = buildEvaluation(EvaluationStatus.MANAGER_REVIEW);
        when(evaluationRepository.findByIdAndFilialeId(evaluationId, filialeId)).thenReturn(Optional.of(evaluation));

        var command = new EvaluationUseCase.SubmitEvaluationCommand(List.of(), null, evaluatorId);
        assertThatThrownBy(() -> useCase.submitScores(evaluationId, filialeId, command))
                .isInstanceOf(InvalidEvaluationStatusException.class);
    }

    @Test
    @DisplayName("getById — lève EvaluationNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(evaluationRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(evaluationId, filialeId))
                .isInstanceOf(EvaluationNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne l'évaluation si trouvée")
    void getById_returnsEvaluationWhenFound() {
        Evaluation evaluation = buildEvaluation(EvaluationStatus.DRAFT);
        when(evaluationRepository.findByIdAndFilialeId(evaluationId, filialeId)).thenReturn(Optional.of(evaluation));

        Evaluation result = useCase.getById(evaluationId, filialeId);

        assertThat(result.getId()).isEqualTo(evaluationId);
        assertThat(result.getStatus()).isEqualTo(EvaluationStatus.DRAFT);
    }

    @Test
    @DisplayName("listByEmployee — délègue au repository")
    void listByEmployee_delegatesToRepository() {
        when(evaluationRepository.findByEmployee(eq(employeeId), eq(filialeId),
                any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        var filter = new EvaluationUseCase.EvaluationFilter(null, null, null, null, null);
        PagedResult<Evaluation> result = useCase.listByEmployee(employeeId, filialeId, filter, 0, 20);

        assertThat(result.content()).isEmpty();
    }

    @Test
    @DisplayName("complete — lève EvaluationNotFoundException si introuvable")
    void complete_throwsWhenNotFound() {
        when(evaluationRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.complete(evaluationId, filialeId))
                .isInstanceOf(EvaluationNotFoundException.class);
    }

    // ---- Helpers ----

    private final UUID createdBy = UUID.randomUUID();

    private EvaluationUseCase.CreateEvaluationCommand buildCreateCommand() {
        return new EvaluationUseCase.CreateEvaluationCommand(
                templateId, employeeId, filialeId, evaluatorId,
                EvaluationType.ANNUAL,
                LocalDate.now().minusMonths(6), LocalDate.now(),
                createdBy);
    }

    private EvaluationTemplate buildTemplate() {
        return EvaluationTemplate.builder()
                .id(templateId)
                .filialeId(filialeId)
                .name("Grille annuelle")
                .active(true)
                .criteria(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private Evaluation buildEvaluation(EvaluationStatus status) {
        return Evaluation.builder()
                .id(evaluationId)
                .employeeId(employeeId)
                .templateId(templateId)
                .filialeId(filialeId)
                .evaluatorId(evaluatorId)
                .periodStart(LocalDate.now().minusMonths(6))
                .periodEnd(LocalDate.now())
                .type(EvaluationType.ANNUAL)
                .status(status)
                .scores(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
