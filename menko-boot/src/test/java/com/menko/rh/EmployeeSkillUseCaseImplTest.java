package com.menko.rh;

import com.menko.rh.application.usecase.EmployeeSkillUseCaseImpl;
import com.menko.rh.domain.exception.*;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmployeeSkillUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeSkillRepositoryPort;
import com.menko.rh.domain.port.out.SkillRepositoryPort;
import com.menko.rh.domain.valueobject.GapAnalysis;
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
@DisplayName("Tests unitaires — EmployeeSkillUseCaseImpl")
class EmployeeSkillUseCaseImplTest {

    @Mock private EmployeeSkillRepositoryPort employeeSkillRepository;
    @Mock private EmployeeRepositoryPort      employeeRepository;
    @Mock private SkillRepositoryPort         skillRepository;

    private EmployeeSkillUseCaseImpl useCase;

    private final UUID filialeId      = UUID.randomUUID();
    private final UUID employeeId     = UUID.randomUUID();
    private final UUID skillId        = UUID.randomUUID();
    private final UUID skillEntryId   = UUID.randomUUID();
    private final UUID positionId     = UUID.randomUUID();
    private final UUID userId         = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new EmployeeSkillUseCaseImpl(employeeSkillRepository, employeeRepository, skillRepository);
    }

    // ---- addSkill ----

    @Test
    @DisplayName("addSkill — lève EmployeeNotFoundException si employé introuvable dans la filiale")
    void addSkill_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.addSkill(buildAddCommand()))
                .isInstanceOf(EmployeeNotFoundException.class);

        verifyNoInteractions(skillRepository, employeeSkillRepository);
    }

    @Test
    @DisplayName("addSkill — lève SkillNotFoundException si compétence introuvable")
    void addSkill_throwsWhenSkillNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(skillRepository.findById(skillId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.addSkill(buildAddCommand()))
                .isInstanceOf(SkillNotFoundException.class);
    }

    @Test
    @DisplayName("addSkill — lève DuplicateSkillException si employé possède déjà cette compétence")
    void addSkill_throwsWhenAlreadyExists() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(buildSkill()));
        when(employeeSkillRepository.existsByEmployeeIdAndSkillId(employeeId, skillId)).thenReturn(true);

        assertThatThrownBy(() -> useCase.addSkill(buildAddCommand()))
                .isInstanceOf(DuplicateSkillException.class);
    }

    @Test
    @DisplayName("addSkill — sauvegarde la compétence avec le bon niveau et les bons IDs")
    void addSkill_savesWithCorrectData() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(buildSkill()));
        when(employeeSkillRepository.existsByEmployeeIdAndSkillId(any(), any())).thenReturn(false);
        when(employeeSkillRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EmployeeSkill result = useCase.addSkill(buildAddCommand());

        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getSkillId()).isEqualTo(skillId);
        assertThat(result.getCurrentLevel()).isEqualTo(3);
    }

    // ---- updateSkill ----

    @Test
    @DisplayName("updateSkill — lève EmployeeSkillNotFoundException si entrée introuvable")
    void updateSkill_throwsWhenNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(employeeSkillRepository.findById(skillEntryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.updateSkill(
                new EmployeeSkillUseCase.UpdateEmployeeSkillCommand(
                        skillEntryId, employeeId, filialeId, 4, "updated", userId)))
                .isInstanceOf(EmployeeSkillNotFoundException.class);
    }

    @Test
    @DisplayName("updateSkill — met à jour le niveau et les notes")
    void updateSkill_updatesLevelAndNotes() {
        EmployeeSkill existing = buildEmployeeSkill(3);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(employeeSkillRepository.findById(skillEntryId))
                .thenReturn(Optional.of(existing));
        when(employeeSkillRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EmployeeSkill result = useCase.updateSkill(
                new EmployeeSkillUseCase.UpdateEmployeeSkillCommand(
                        skillEntryId, employeeId, filialeId, 5, "Expert confirmé", userId));

        assertThat(result.getCurrentLevel()).isEqualTo(5);
        assertThat(result.getNotes()).isEqualTo("Expert confirmé");
    }

    // ---- removeSkill ----

    @Test
    @DisplayName("removeSkill — supprime l'entrée si trouvée et appartenant à l'employé")
    void removeSkill_deletesEntry() {
        EmployeeSkill entry = buildEmployeeSkill(2);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(employeeSkillRepository.findById(skillEntryId)).thenReturn(Optional.of(entry));

        useCase.removeSkill(skillEntryId, employeeId, filialeId);

        verify(employeeSkillRepository).deleteById(skillEntryId);
    }

    // ---- gapAnalysis ----

    @Test
    @DisplayName("gapAnalysis — retourne 100% de couverture si aucune compétence requise pour le poste")
    void gapAnalysis_returns100PercentWhenNoRequirements() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(employeeSkillRepository.findByPositionId(positionId)).thenReturn(List.of());
        when(employeeSkillRepository.findByEmployeeId(employeeId)).thenReturn(List.of());

        GapAnalysis result = useCase.gapAnalysis(employeeId, positionId, filialeId);

        assertThat(result.coveragePercent()).isEqualTo(100.0);
        assertThat(result.items()).isEmpty();
    }

    @Test
    @DisplayName("gapAnalysis — calcule correctement le gap et la couverture")
    void gapAnalysis_calculatesCorrectGapAndCoverage() {
        UUID skillId2 = UUID.randomUUID();

        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));

        // Poste requiert 2 compétences : skillId (niveau 3) et skillId2 (niveau 4)
        when(employeeSkillRepository.findByPositionId(positionId)).thenReturn(List.of(
                new PositionRequiredSkill(positionId, skillId, 3),
                new PositionRequiredSkill(positionId, skillId2, 4)
        ));

        // Employé a skillId à niveau 3 (OK) mais pas skillId2
        when(employeeSkillRepository.findByEmployeeId(employeeId)).thenReturn(List.of(
                buildEmployeeSkill(3)  // skillId à niveau 3
        ));

        when(skillRepository.findById(skillId))
                .thenReturn(Optional.of(buildSkill(skillId, "JAVA", "Java")));
        when(skillRepository.findById(skillId2))
                .thenReturn(Optional.of(buildSkill(skillId2, "SPRING", "Spring")));

        GapAnalysis result = useCase.gapAnalysis(employeeId, positionId, filialeId);

        assertThat(result.items()).hasSize(2);
        assertThat(result.coveragePercent()).isEqualTo(50.0);

        GapAnalysis.GapItem javaItem = result.items().stream()
                .filter(i -> i.skillId().equals(skillId)).findFirst().orElseThrow();
        assertThat(javaItem.gap()).isEqualTo(0);
        assertThat(javaItem.acquired()).isTrue();

        GapAnalysis.GapItem springItem = result.items().stream()
                .filter(i -> i.skillId().equals(skillId2)).findFirst().orElseThrow();
        assertThat(springItem.gap()).isEqualTo(4);
        assertThat(springItem.acquired()).isFalse();
    }

    // ---- setPositionRequiredSkills ----

    @Test
    @DisplayName("setPositionRequiredSkills — supprime les anciens et sauvegarde les nouveaux")
    void setPositionRequiredSkills_replacesAll() {
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(buildSkill(skillId, "JAVA", "Java")));

        useCase.setPositionRequiredSkills(new EmployeeSkillUseCase.SetPositionSkillsCommand(
                positionId, filialeId,
                List.of(new EmployeeSkillUseCase.RequiredSkillItem(skillId, 3))));

        verify(employeeSkillRepository).deleteAllByPositionId(positionId);
        verify(employeeSkillRepository).savePositionRequiredSkill(
                new PositionRequiredSkill(positionId, skillId, 3));
    }

    // ---- Builders ----

    private EmployeeSkillUseCase.AddEmployeeSkillCommand buildAddCommand() {
        return new EmployeeSkillUseCase.AddEmployeeSkillCommand(
                employeeId, filialeId, skillId, 3, "Bon niveau", userId);
    }

    private Employee buildEmployee() {
        return Employee.builder()
                .id(employeeId).filialeId(filialeId).employeeNumber("MKD-2026-0001")
                .firstName("Ismael").lastName("Koné").hireDate(LocalDate.now())
                .contractType(ContractType.CDI).contractStartDate(LocalDate.now())
                .employmentStatus(EmploymentStatus.ACTIVE)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private EmployeeSkill buildEmployeeSkill(int level) {
        return EmployeeSkill.builder()
                .id(skillEntryId).employeeId(employeeId).skillId(skillId)
                .currentLevel(level).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private Skill buildSkill() {
        return buildSkill(skillId, "JAVA", "Java");
    }

    private Skill buildSkill(UUID id, String code, String label) {
        return Skill.builder()
                .id(id).categoryId(UUID.randomUUID()).code(code).label(label)
                .active(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }
}
