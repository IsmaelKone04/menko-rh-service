package com.menko.rh;

import com.menko.rh.application.usecase.SkillUseCaseImpl;
import com.menko.rh.domain.exception.DuplicateSkillException;
import com.menko.rh.domain.exception.SkillCategoryNotFoundException;
import com.menko.rh.domain.exception.SkillNotFoundException;
import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.model.SkillType;
import com.menko.rh.domain.port.in.SkillUseCase;
import com.menko.rh.domain.port.out.SkillRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — SkillUseCaseImpl")
class SkillUseCaseImplTest {

    @Mock private SkillRepositoryPort skillRepository;

    private SkillUseCaseImpl useCase;

    private final UUID categoryId = UUID.randomUUID();
    private final UUID skillId    = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new SkillUseCaseImpl(skillRepository);
    }

    // ---- createCategory ----

    @Test
    @DisplayName("createCategory — lève DuplicateSkillException si le code existe déjà")
    void createCategory_throwsWhenCodeExists() {
        when(skillRepository.findCategoryByCode("DEV")).thenReturn(Optional.of(buildCategory()));

        assertThatThrownBy(() -> useCase.createCategory(
                new SkillUseCase.CreateSkillCategoryCommand("DEV", "Développement", SkillType.TECHNICAL, null)))
                .isInstanceOf(DuplicateSkillException.class);

        verify(skillRepository, never()).saveCategory(any());
    }

    @Test
    @DisplayName("createCategory — normalise le code en majuscules avant sauvegarde")
    void createCategory_uppercasesCode() {
        when(skillRepository.findCategoryByCode("dev")).thenReturn(Optional.empty());
        when(skillRepository.saveCategory(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.createCategory(
                new SkillUseCase.CreateSkillCategoryCommand("dev", "Dev", SkillType.TECHNICAL, null));

        ArgumentCaptor<SkillCategory> captor = ArgumentCaptor.forClass(SkillCategory.class);
        verify(skillRepository).saveCategory(captor.capture());
        assertThat(captor.getValue().getCode()).isEqualTo("DEV");
    }

    @Test
    @DisplayName("createCategory — retourne la catégorie sauvegardée avec active=true")
    void createCategory_returnsActiveCategory() {
        when(skillRepository.findCategoryByCode(any())).thenReturn(Optional.empty());
        when(skillRepository.saveCategory(any())).thenAnswer(inv -> inv.getArgument(0));

        SkillCategory result = useCase.createCategory(
                new SkillUseCase.CreateSkillCategoryCommand("MGMT", "Management", SkillType.MANAGERIAL, "Desc"));

        assertThat(result.isActive()).isTrue();
        assertThat(result.getType()).isEqualTo(SkillType.MANAGERIAL);
    }

    // ---- createSkill ----

    @Test
    @DisplayName("createSkill — lève SkillCategoryNotFoundException si catégorie introuvable")
    void createSkill_throwsWhenCategoryNotFound() {
        when(skillRepository.findCategoryById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.createSkill(
                new SkillUseCase.CreateSkillCommand(categoryId, "JAVA", "Java", null)))
                .isInstanceOf(SkillCategoryNotFoundException.class);
    }

    @Test
    @DisplayName("createSkill — lève DuplicateSkillException si le code existe déjà")
    void createSkill_throwsWhenCodeExists() {
        when(skillRepository.findCategoryById(categoryId)).thenReturn(Optional.of(buildCategory()));
        when(skillRepository.existsByCode("JAVA")).thenReturn(true);

        assertThatThrownBy(() -> useCase.createSkill(
                new SkillUseCase.CreateSkillCommand(categoryId, "JAVA", "Java", null)))
                .isInstanceOf(DuplicateSkillException.class);
    }

    @Test
    @DisplayName("createSkill — normalise le code en majuscules et sauvegarde")
    void createSkill_uppercasesCodeAndSaves() {
        when(skillRepository.findCategoryById(categoryId)).thenReturn(Optional.of(buildCategory()));
        when(skillRepository.existsByCode("java")).thenReturn(false);
        when(skillRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.createSkill(new SkillUseCase.CreateSkillCommand(categoryId, "java", "Java", "Langage Java"));

        ArgumentCaptor<Skill> captor = ArgumentCaptor.forClass(Skill.class);
        verify(skillRepository).save(captor.capture());
        assertThat(captor.getValue().getCode()).isEqualTo("JAVA");
        assertThat(captor.getValue().isActive()).isTrue();
        assertThat(captor.getValue().getCategoryId()).isEqualTo(categoryId);
    }

    // ---- updateSkill ----

    @Test
    @DisplayName("updateSkill — lève SkillNotFoundException si compétence introuvable")
    void updateSkill_throwsWhenNotFound() {
        when(skillRepository.findById(skillId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.updateSkill(
                new SkillUseCase.UpdateSkillCommand(skillId, "Java 21", null, true)))
                .isInstanceOf(SkillNotFoundException.class);
    }

    @Test
    @DisplayName("updateSkill — met à jour label, description et active")
    void updateSkill_updatesFields() {
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(buildSkill()));
        when(skillRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Skill result = useCase.updateSkill(
                new SkillUseCase.UpdateSkillCommand(skillId, "Java 21", "LTS", false));

        assertThat(result.getLabel()).isEqualTo("Java 21");
        assertThat(result.getDescription()).isEqualTo("LTS");
        assertThat(result.isActive()).isFalse();
    }

    // ---- getById ----

    @Test
    @DisplayName("getById — lève SkillNotFoundException si compétence introuvable")
    void getById_throwsWhenNotFound() {
        when(skillRepository.findById(skillId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(skillId))
                .isInstanceOf(SkillNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne la compétence si trouvée")
    void getById_returnsSkill() {
        when(skillRepository.findById(skillId)).thenReturn(Optional.of(buildSkill()));

        Skill result = useCase.getById(skillId);

        assertThat(result.getId()).isEqualTo(skillId);
    }

    // ---- listSkills ----

    @Test
    @DisplayName("listSkills — délègue à findByFilters du port avec les bons paramètres")
    void listSkills_delegatesToPort() {
        PagedResult<Skill> expected = new PagedResult<>(List.of(buildSkill()), 1L, 1, 0, 20);
        when(skillRepository.findByFilters(any(), any(), anyBoolean(), any(), anyInt(), anyInt()))
                .thenReturn(expected);

        SkillUseCase.SkillFilter filter =
                new SkillUseCase.SkillFilter(null, SkillType.TECHNICAL, true, "Java");
        PagedResult<Skill> result = useCase.listSkills(filter, 0, 20);

        assertThat(result.totalElements()).isEqualTo(1L);
        verify(skillRepository).findByFilters(null, SkillType.TECHNICAL, true, "Java", 0, 20);
    }

    // ---- listCategories ----

    @Test
    @DisplayName("listCategories — retourne uniquement les actives quand activeOnly=true")
    void listCategories_filtersActiveOnly() {
        when(skillRepository.findAllCategories(true)).thenReturn(List.of(buildCategory()));

        List<SkillCategory> result = useCase.listCategories(true);

        assertThat(result).hasSize(1);
        verify(skillRepository).findAllCategories(true);
    }

    // ---- Builders ----

    private SkillCategory buildCategory() {
        return SkillCategory.builder()
                .id(categoryId).code("DEV").label("Développement")
                .type(SkillType.TECHNICAL).active(true).build();
    }

    private Skill buildSkill() {
        return Skill.builder()
                .id(skillId).categoryId(categoryId).code("JAVA").label("Java")
                .active(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }
}
