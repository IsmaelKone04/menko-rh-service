package com.menko.rh;

import com.menko.rh.application.usecase.DepartmentUseCaseImpl;
import com.menko.rh.domain.exception.DepartmentNotFoundException;
import com.menko.rh.domain.model.Department;
import com.menko.rh.domain.port.in.DepartmentUseCase;
import com.menko.rh.domain.port.out.DepartmentRepositoryPort;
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
@DisplayName("Tests unitaires — DepartmentUseCaseImpl")
class DepartmentUseCaseImplTest {

    @Mock
    private DepartmentRepositoryPort departmentRepository;

    private DepartmentUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID deptId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new DepartmentUseCaseImpl(departmentRepository);
    }

    @Test
    @DisplayName("createDepartment — code est mis en majuscules avant sauvegarde")
    void createDepartment_codeIsUppercased() {
        var command = new DepartmentUseCase.CreateDepartmentCommand(
                filialeId, null, "Ressources Humaines", "rh", "Dept RH", userId);
        when(departmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Department result = useCase.createDepartment(command);

        assertThat(result.getCode()).isEqualTo("RH");
    }

    @Test
    @DisplayName("createDepartment — active=true à la création")
    void createDepartment_isActiveByDefault() {
        var command = new DepartmentUseCase.CreateDepartmentCommand(
                filialeId, null, "Finance", "FIN", null, userId);
        when(departmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Department result = useCase.createDepartment(command);

        assertThat(result.isActive()).isTrue();
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
        assertThat(result.getCreatedBy()).isEqualTo(userId);
    }

    @Test
    @DisplayName("updateDepartment — met à jour nom et description")
    void updateDepartment_updatesFields() {
        Department existing = buildDept(deptId, filialeId);
        when(departmentRepository.findByIdAndFilialeId(deptId, filialeId)).thenReturn(Optional.of(existing));
        when(departmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new DepartmentUseCase.UpdateDepartmentCommand(deptId, filialeId, "Nouveau nom", "Nouvelle desc", userId);
        Department result = useCase.updateDepartment(command);

        assertThat(result.getNom()).isEqualTo("Nouveau nom");
        assertThat(result.getDescription()).isEqualTo("Nouvelle desc");
        assertThat(result.getUpdatedBy()).isEqualTo(userId);
    }

    @Test
    @DisplayName("updateDepartment — lève DepartmentNotFoundException si introuvable")
    void updateDepartment_throwsWhenNotFound() {
        when(departmentRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new DepartmentUseCase.UpdateDepartmentCommand(deptId, filialeId, "X", null, userId);

        assertThatThrownBy(() -> useCase.updateDepartment(command))
                .isInstanceOf(DepartmentNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne le département si trouvé")
    void getById_returnsWhenFound() {
        Department dept = buildDept(deptId, filialeId);
        when(departmentRepository.findByIdAndFilialeId(deptId, filialeId)).thenReturn(Optional.of(dept));

        Department result = useCase.getById(deptId, filialeId);

        assertThat(result.getId()).isEqualTo(deptId);
    }

    @Test
    @DisplayName("getById — lève DepartmentNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(departmentRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(deptId, filialeId))
                .isInstanceOf(DepartmentNotFoundException.class);
    }

    @Test
    @DisplayName("listByFiliale — activeOnly=true appelle findByFilialeIdAndActive")
    void listByFiliale_activeOnly_callsCorrectRepo() {
        when(departmentRepository.findByFilialeIdAndActive(filialeId, true)).thenReturn(List.of());

        useCase.listByFiliale(filialeId, true);

        verify(departmentRepository).findByFilialeIdAndActive(filialeId, true);
        verify(departmentRepository, never()).findByFilialeId(any());
    }

    @Test
    @DisplayName("listByFiliale — activeOnly=false appelle findByFilialeId")
    void listByFiliale_all_callsCorrectRepo() {
        when(departmentRepository.findByFilialeId(filialeId)).thenReturn(List.of());

        useCase.listByFiliale(filialeId, false);

        verify(departmentRepository).findByFilialeId(filialeId);
        verify(departmentRepository, never()).findByFilialeIdAndActive(any(), anyBoolean());
    }

    @Test
    @DisplayName("assignManager — assigne le manager et sauvegarde")
    void assignManager_assignsAndSaves() {
        UUID managerId = UUID.randomUUID();
        Department dept = buildDept(deptId, filialeId);
        when(departmentRepository.findByIdAndFilialeId(deptId, filialeId)).thenReturn(Optional.of(dept));

        useCase.assignManager(deptId, filialeId, managerId, userId);

        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository).save(captor.capture());
        assertThat(captor.getValue().getManagerUserId()).isEqualTo(managerId);
    }

    @Test
    @DisplayName("assignManager — lève DepartmentNotFoundException si introuvable")
    void assignManager_throwsWhenNotFound() {
        when(departmentRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.assignManager(deptId, filialeId, userId, userId))
                .isInstanceOf(DepartmentNotFoundException.class);
    }

    @Test
    @DisplayName("activate — passe active à true et sauvegarde")
    void activate_setsActiveTrue() {
        Department dept = buildDept(deptId, filialeId);
        when(departmentRepository.findByIdAndFilialeId(deptId, filialeId)).thenReturn(Optional.of(dept));

        useCase.activate(deptId, filialeId, userId);

        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    @DisplayName("deactivate — passe active à false et sauvegarde")
    void deactivate_setsActiveFalse() {
        Department dept = buildDept(deptId, filialeId);
        when(departmentRepository.findByIdAndFilialeId(deptId, filialeId)).thenReturn(Optional.of(dept));

        useCase.deactivate(deptId, filialeId, userId);

        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    private Department buildDept(UUID id, UUID filiale) {
        return Department.builder()
                .id(id)
                .filialeId(filiale)
                .nom("Test Dept")
                .code("TEST")
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(userId)
                .updatedBy(userId)
                .build();
    }
}
