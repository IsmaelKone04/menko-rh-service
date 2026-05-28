package com.menko.rh;

import com.menko.rh.application.usecase.EmployeeUseCaseImpl;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.exception.InvalidContractException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmployeeUseCase;
import com.menko.rh.domain.port.out.CareerHistoryRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.MatriculeSequenceRepositoryPort;
import com.menko.rh.domain.valueobject.MatriculeSequence;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
@DisplayName("Tests unitaires — EmployeeUseCaseImpl")
class EmployeeUseCaseImplTest {

    @Mock
    private EmployeeRepositoryPort employeeRepository;
    @Mock
    private CareerHistoryRepositoryPort careerHistoryRepository;
    @Mock
    private MatriculeSequenceRepositoryPort matriculeSequenceRepository;

    private EmployeeUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID deptId = UUID.randomUUID();
    private final UUID posId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new EmployeeUseCaseImpl(employeeRepository, careerHistoryRepository, matriculeSequenceRepository);
    }

    @Test
    @DisplayName("createEmployee — sans probationEndDate → statut ACTIVE")
    void createEmployee_withoutProbation_setsStatusActive() {
        mockMatriculeSequence();
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employee result = useCase.createEmployee(buildCreateCommand(null));

        assertThat(result.getEmploymentStatus()).isEqualTo(EmploymentStatus.ACTIVE);
    }

    @Test
    @DisplayName("createEmployee — avec probationEndDate → statut PROBATION")
    void createEmployee_withProbation_setsStatusProbation() {
        mockMatriculeSequence();
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employee result = useCase.createEmployee(buildCreateCommand(LocalDate.now().plusMonths(3)));

        assertThat(result.getEmploymentStatus()).isEqualTo(EmploymentStatus.PROBATION);
    }

    @Test
    @DisplayName("createEmployee — sauvegarde l'employé ET l'historique de carrière HIRE")
    void createEmployee_savesEmployeeAndCareerHistory() {
        mockMatriculeSequence();
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.createEmployee(buildCreateCommand(null));

        verify(employeeRepository, times(1)).save(any(Employee.class));
        ArgumentCaptor<CareerHistory> histCaptor = ArgumentCaptor.forClass(CareerHistory.class);
        verify(careerHistoryRepository, times(1)).save(histCaptor.capture());
        assertThat(histCaptor.getValue().getChangeType()).isEqualTo(CareerChangeType.HIRE);
    }

    @Test
    @DisplayName("updateEmployee — met à jour les informations personnelles")
    void updateEmployee_updatesPersonalInfo() {
        Employee existing = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmployeeUseCase.UpdateEmployeeCommand(
                employeeId, filialeId, "Jean", "Dupont",
                LocalDate.of(1990, 1, 1), GenderType.MALE, "Camerounaise",
                "CN-12345", null, "jean@personal.com",
                "+237600000001", null, "12 Rue de la Paix", "Yaoundé", "Cameroun", userId);

        Employee result = useCase.updateEmployee(command);

        assertThat(result.getFirstName()).isEqualTo("Jean");
        assertThat(result.getCity()).isEqualTo("Yaoundé");
    }

    @Test
    @DisplayName("updateEmployee — lève EmployeeNotFoundException si introuvable")
    void updateEmployee_throwsWhenNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new EmployeeUseCase.UpdateEmployeeCommand(
                employeeId, filialeId, "X", "Y", null, null, null, null, null, null, null, null, null, null, null, userId);

        assertThatThrownBy(() -> useCase.updateEmployee(command))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne l'employé si trouvé")
    void getById_returnsEmployee() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));

        Employee result = useCase.getById(employeeId, filialeId);

        assertThat(result.getId()).isEqualTo(employeeId);
    }

    @Test
    @DisplayName("getById — lève EmployeeNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(employeeId, filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("listByFiliale — avec search, appelle search()")
    void listByFiliale_withSearch_callsSearch() {
        var filter = new EmployeeUseCase.EmployeeFilter(filialeId, null, null, null, null, "Dupont");
        when(employeeRepository.search(eq(filialeId), eq("Dupont"), anyInt(), anyInt(), anyString()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        useCase.listByFiliale(filter, 0, 20, "lastName,asc");

        verify(employeeRepository).search(eq(filialeId), eq("Dupont"), anyInt(), anyInt(), anyString());
        verify(employeeRepository, never()).findByFilialeId(any(), anyInt(), anyInt(), any());
    }

    @Test
    @DisplayName("listByFiliale — avec departmentId, appelle findByFilialeIdAndDepartmentId()")
    void listByFiliale_withDepartmentFilter_callsCorrectRepo() {
        var filter = new EmployeeUseCase.EmployeeFilter(filialeId, deptId, null, null, null, null);
        when(employeeRepository.findByFilialeIdAndDepartmentId(eq(filialeId), eq(deptId), anyInt(), anyInt(), any()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        useCase.listByFiliale(filter, 0, 20, null);

        verify(employeeRepository).findByFilialeIdAndDepartmentId(eq(filialeId), eq(deptId), anyInt(), anyInt(), any());
    }

    @Test
    @DisplayName("listByFiliale — sans filtre, appelle findByFilialeId()")
    void listByFiliale_noFilter_callsFindByFilialeId() {
        var filter = new EmployeeUseCase.EmployeeFilter(filialeId, null, null, null, null, null);
        when(employeeRepository.findByFilialeId(eq(filialeId), anyInt(), anyInt(), any()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        useCase.listByFiliale(filter, 0, 20, "lastName,asc");

        verify(employeeRepository).findByFilialeId(eq(filialeId), anyInt(), anyInt(), any());
    }

    @Test
    @DisplayName("promote — sauvegarde l'employé et l'historique PROMOTION")
    void promote_savesEmployeeAndHistory() {
        Employee emp = buildEmployee();
        UUID newPosId = UUID.randomUUID();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmployeeUseCase.PromoteCommand(employeeId, filialeId, newPosId, null, userId);
        CareerHistory result = useCase.promote(command);

        assertThat(result.getChangeType()).isEqualTo(CareerChangeType.PROMOTION);
        verify(employeeRepository).save(any());
    }

    @Test
    @DisplayName("suspend — change le statut à SUSPENDED")
    void suspend_changesStatusToSuspended() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CareerHistory result = useCase.suspend(employeeId, filialeId, userId);

        assertThat(result.getEmploymentStatusTo()).isEqualTo(EmploymentStatus.SUSPENDED);
        assertThat(emp.getEmploymentStatus()).isEqualTo(EmploymentStatus.SUSPENDED);
    }

    @Test
    @DisplayName("goOnLeave — change le statut à ON_LEAVE")
    void goOnLeave_changesStatusToOnLeave() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CareerHistory result = useCase.goOnLeave(employeeId, filialeId, userId);

        assertThat(result.getEmploymentStatusTo()).isEqualTo(EmploymentStatus.ON_LEAVE);
    }

    @Test
    @DisplayName("returnFromLeave — change le statut à ACTIVE")
    void returnFromLeave_changesStatusToActive() {
        Employee emp = buildEmployee();
        emp.goOnLeave(userId);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CareerHistory result = useCase.returnFromLeave(employeeId, filialeId, userId);

        assertThat(result.getEmploymentStatusTo()).isEqualTo(EmploymentStatus.ACTIVE);
    }

    @Test
    @DisplayName("changeContract — CDD sans date de fin lève InvalidContractException")
    void changeContract_cddWithoutEndDate_throwsException() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));

        var command = new EmployeeUseCase.ChangeContractCommand(employeeId, filialeId, ContractType.CDD, null, userId);

        assertThatThrownBy(() -> useCase.changeContract(command))
                .isInstanceOf(InvalidContractException.class);
    }

    @Test
    @DisplayName("terminate — change le statut à TERMINATED")
    void terminate_changesStatusToTerminated() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmployeeUseCase.TerminateCommand(
                employeeId, filialeId, LocalDate.now(), "Faute grave",
                CareerChangeType.TERMINATION, userId);

        CareerHistory result = useCase.terminate(command);

        assertThat(result.getEmploymentStatusTo()).isEqualTo(EmploymentStatus.TERMINATED);
        assertThat(result.getChangeType()).isEqualTo(CareerChangeType.TERMINATION);
    }

    @Test
    @DisplayName("delete — vérifie l'existence puis supprime")
    void delete_verifiesAndDeletes() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));

        useCase.delete(employeeId, filialeId);

        verify(employeeRepository).delete(employeeId);
    }

    @Test
    @DisplayName("delete — lève EmployeeNotFoundException si introuvable")
    void delete_throwsWhenNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete(employeeId, filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("listCareerHistory — lève EmployeeNotFoundException si employé introuvable")
    void listCareerHistory_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.listCareerHistory(employeeId, filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("listCareerHistory — retourne l'historique si employé trouvé")
    void listCareerHistory_returnsHistoryWhenFound() {
        Employee emp = buildEmployee();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.of(emp));
        when(careerHistoryRepository.findByEmployeeId(employeeId)).thenReturn(List.of());

        List<CareerHistory> result = useCase.listCareerHistory(employeeId, filialeId);

        assertThat(result).isEmpty();
        verify(careerHistoryRepository).findByEmployeeId(employeeId);
    }

    private void mockMatriculeSequence() {
        MatriculeSequence seq = new MatriculeSequence(filialeId, "MKD", "MKD-{YEAR}-{SEQ:4}", 0);
        when(matriculeSequenceRepository.getAndIncrement(filialeId)).thenReturn(seq);
    }

    private EmployeeUseCase.CreateEmployeeCommand buildCreateCommand(LocalDate probationEndDate) {
        return new EmployeeUseCase.CreateEmployeeCommand(
                userId, filialeId, deptId, posId, null,
                "Ismael", "Koné",
                LocalDate.of(1995, 6, 15), GenderType.MALE, "Camerounaise",
                "CN-001", null, "ismael.kone@menko.cm",
                "ismael.kone@personal.com", "+237670000001", null,
                "12 Rue Eto'o", "Yaoundé", "Cameroun",
                LocalDate.of(2024, 1, 1), ContractType.CDI,
                LocalDate.of(2024, 1, 1), null, probationEndDate);
    }

    private Employee buildEmployee() {
        return Employee.builder()
                .id(employeeId)
                .userId(userId)
                .filialeId(filialeId)
                .departmentId(deptId)
                .positionId(posId)
                .employeeNumber("MKD-2026-0001")
                .firstName("Ismael")
                .lastName("Koné")
                .professionalEmail("ismael.kone@menko.cm")
                .hireDate(LocalDate.of(2024, 1, 1))
                .contractType(ContractType.CDI)
                .contractStartDate(LocalDate.of(2024, 1, 1))
                .employmentStatus(EmploymentStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(userId)
                .updatedBy(userId)
                .build();
    }
}
