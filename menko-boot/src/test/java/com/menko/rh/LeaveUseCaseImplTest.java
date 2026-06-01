package com.menko.rh;

import com.menko.rh.application.usecase.LeaveUseCaseImpl;
import com.menko.rh.domain.exception.*;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.LeaveUseCase;
import com.menko.rh.domain.port.out.*;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — LeaveUseCaseImpl")
class LeaveUseCaseImplTest {

    @Mock private LeaveRequestRepositoryPort leaveRequestRepository;
    @Mock private LeaveTypeRepositoryPort    leaveTypeRepository;
    @Mock private LeaveBalanceRepositoryPort leaveBalanceRepository;
    @Mock private HolidayRepositoryPort      holidayRepository;
    @Mock private EmployeeRepositoryPort     employeeRepository;

    private LeaveUseCaseImpl useCase;

    private final UUID filialeId  = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID leaveTypeId = UUID.randomUUID();
    private final UUID requestId  = UUID.randomUUID();
    private final UUID managerId  = UUID.randomUUID();
    private final UUID rhId       = UUID.randomUUID();

    private final LocalDate startDate = LocalDate.of(2026, 6, 1);
    private final LocalDate endDate   = LocalDate.of(2026, 6, 5);

    @BeforeEach
    void setUp() {
        useCase = new LeaveUseCaseImpl(
                leaveRequestRepository, leaveTypeRepository,
                leaveBalanceRepository, holidayRepository, employeeRepository);
    }

    // ---- submitRequest ----

    @Test
    @DisplayName("submitRequest — lève EmployeeNotFoundException si employé introuvable dans la filiale")
    void submitRequest_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.submitRequest(validSubmitCommand()))
                .isInstanceOf(EmployeeNotFoundException.class);

        verifyNoInteractions(leaveRequestRepository, holidayRepository);
    }

    @Test
    @DisplayName("submitRequest — lève LeaveTypeNotFoundException si le type de congé est introuvable")
    void submitRequest_throwsWhenLeaveTypeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.submitRequest(validSubmitCommand()))
                .isInstanceOf(LeaveTypeNotFoundException.class);
    }

    @Test
    @DisplayName("submitRequest — lève IllegalArgumentException si le type de congé est inactif")
    void submitRequest_throwsWhenLeaveTypeInactive() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(false, null)));

        assertThatThrownBy(() -> useCase.submitRequest(validSubmitCommand()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inactif");
    }

    @Test
    @DisplayName("submitRequest — lève IllegalArgumentException si endDate avant startDate")
    void submitRequest_throwsWhenEndBeforeStart() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, null)));

        LeaveUseCase.SubmitLeaveRequestCommand cmd = new LeaveUseCase.SubmitLeaveRequestCommand(
                employeeId, filialeId, leaveTypeId,
                LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 1),
                false, null, null, null, managerId);

        assertThatThrownBy(() -> useCase.submitRequest(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fin doit être postérieure");
    }

    @Test
    @DisplayName("submitRequest — lève LeaveRequestOverlapException si chevauchement détecté")
    void submitRequest_throwsWhenOverlap() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, null)));
        when(leaveRequestRepository.existsOverlap(eq(employeeId), eq(startDate), eq(endDate), any()))
                .thenReturn(true);

        assertThatThrownBy(() -> useCase.submitRequest(validSubmitCommand()))
                .isInstanceOf(LeaveRequestOverlapException.class);
    }

    @Test
    @DisplayName("submitRequest — crée la demande avec statut PENDING (type sans limite de jours)")
    void submitRequest_createsPendingRequestForUnlimitedType() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, null)));
        when(leaveRequestRepository.existsOverlap(any(), any(), any(), any())).thenReturn(false);
        when(holidayRepository.countWorkingDays(filialeId, startDate, endDate)).thenReturn(5);
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = useCase.submitRequest(validSubmitCommand());

        assertThat(result.getStatus()).isEqualTo(LeaveRequestStatus.PENDING);
        assertThat(result.getDaysCount()).isEqualByComparingTo(BigDecimal.valueOf(5));
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
        assertThat(result.getId()).isNotNull();
        verifyNoInteractions(leaveBalanceRepository);
    }

    @Test
    @DisplayName("submitRequest — demi-journée = 0.5 jour, sans appel countWorkingDays")
    void submitRequest_halfDayCreatesHalfDayRequest() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, null)));
        when(leaveRequestRepository.existsOverlap(any(), any(), any(), any())).thenReturn(false);
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveUseCase.SubmitLeaveRequestCommand cmd = new LeaveUseCase.SubmitLeaveRequestCommand(
                employeeId, filialeId, leaveTypeId,
                startDate, startDate, true, "AM", null, null, managerId);

        LeaveRequest result = useCase.submitRequest(cmd);

        assertThat(result.getDaysCount()).isEqualByComparingTo(new BigDecimal("0.5"));
        assertThat(result.isHalfDay()).isTrue();
        verify(holidayRepository, never()).countWorkingDays(any(), any(), any());
    }

    @Test
    @DisplayName("submitRequest — lève InsufficientLeaveBalanceException si solde insuffisant")
    void submitRequest_throwsWhenInsufficientBalance() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveRequestRepository.existsOverlap(any(), any(), any(), any())).thenReturn(false);
        when(holidayRepository.countWorkingDays(filialeId, startDate, endDate)).thenReturn(5);
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(employeeId, leaveTypeId, 2026))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(2), BigDecimal.ZERO, BigDecimal.ZERO)));

        assertThatThrownBy(() -> useCase.submitRequest(validSubmitCommand()))
                .isInstanceOf(InsufficientLeaveBalanceException.class);

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitRequest — crédite les jours en attente si type avec limite")
    void submitRequest_creditsPendingDaysForLimitedType() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveRequestRepository.existsOverlap(any(), any(), any(), any())).thenReturn(false);
        when(holidayRepository.countWorkingDays(filialeId, startDate, endDate)).thenReturn(5);
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(employeeId, leaveTypeId, 2026))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(22), BigDecimal.ZERO, BigDecimal.ZERO)));
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.submitRequest(validSubmitCommand());

        ArgumentCaptor<LeaveBalance> balanceCaptor = ArgumentCaptor.forClass(LeaveBalance.class);
        verify(leaveBalanceRepository).save(balanceCaptor.capture());
        assertThat(balanceCaptor.getValue().getPendingDays()).isEqualByComparingTo(BigDecimal.valueOf(5));
    }

    // ---- cancelRequest ----

    @Test
    @DisplayName("cancelRequest — lève LeaveRequestNotFoundException si demande introuvable dans la filiale")
    void cancelRequest_throwsWhenNotFound() {
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.cancelRequest(requestId, employeeId, filialeId))
                .isInstanceOf(LeaveRequestNotFoundException.class);
    }

    @Test
    @DisplayName("cancelRequest — lève IllegalStateException si demande déjà APPROVED")
    void cancelRequest_throwsWhenAlreadyApproved() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.APPROVED)));

        assertThatThrownBy(() -> useCase.cancelRequest(requestId, employeeId, filialeId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APPROVED");
    }

    @Test
    @DisplayName("cancelRequest — annule la demande PENDING et rend les jours pending")
    void cancelRequest_cancelsPendingAndReturnsPendingDays() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.PENDING)));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(eq(employeeId), eq(leaveTypeId), anyInt()))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(22), BigDecimal.ZERO, BigDecimal.valueOf(5))));
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.cancelRequest(requestId, employeeId, filialeId);

        ArgumentCaptor<LeaveRequest> reqCaptor = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(leaveRequestRepository).save(reqCaptor.capture());
        assertThat(reqCaptor.getValue().getStatus()).isEqualTo(LeaveRequestStatus.CANCELLED);

        ArgumentCaptor<LeaveBalance> balanceCaptor = ArgumentCaptor.forClass(LeaveBalance.class);
        verify(leaveBalanceRepository).save(balanceCaptor.capture());
        assertThat(balanceCaptor.getValue().getPendingDays()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ---- managerApprove ----

    @Test
    @DisplayName("managerApprove — lève IllegalStateException si demande n'est pas PENDING")
    void managerApprove_throwsWhenNotPending() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.MANAGER_APPROVED)));

        assertThatThrownBy(() -> useCase.managerApprove(
                new LeaveUseCase.ApproveLeaveRequestCommand(requestId, filialeId, managerId, "ok")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    @DisplayName("managerApprove — passe la demande en MANAGER_APPROVED")
    void managerApprove_setsManagerApproved() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.PENDING)));
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = useCase.managerApprove(
                new LeaveUseCase.ApproveLeaveRequestCommand(requestId, filialeId, managerId, "Validé"));

        assertThat(result.getStatus()).isEqualTo(LeaveRequestStatus.MANAGER_APPROVED);
        assertThat(result.getManagerId()).isEqualTo(managerId);
        assertThat(result.getManagerComment()).isEqualTo("Validé");
        assertThat(result.getManagerValidatedAt()).isNotNull();
    }

    // ---- managerReject ----

    @Test
    @DisplayName("managerReject — passe la demande en REJECTED et rend les jours pending")
    void managerReject_setsRejectedAndReturnsPendingDays() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.PENDING)));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(eq(employeeId), eq(leaveTypeId), anyInt()))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(22), BigDecimal.ZERO, BigDecimal.valueOf(5))));
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = useCase.managerReject(
                new LeaveUseCase.RejectLeaveRequestCommand(requestId, filialeId, managerId, "Refusé"));

        assertThat(result.getStatus()).isEqualTo(LeaveRequestStatus.REJECTED);
    }

    // ---- rhApprove ----

    @Test
    @DisplayName("rhApprove — lève IllegalStateException si demande n'est pas MANAGER_APPROVED")
    void rhApprove_throwsWhenNotManagerApproved() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.PENDING)));

        assertThatThrownBy(() -> useCase.rhApprove(
                new LeaveUseCase.ApproveLeaveRequestCommand(requestId, filialeId, rhId, null)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("MANAGER_APPROVED");
    }

    @Test
    @DisplayName("rhApprove — passe en APPROVED et transfère les jours de pending vers used")
    void rhApprove_setsApprovedAndMovesBalance() {
        when(leaveRequestRepository.findById(requestId))
                .thenReturn(Optional.of(buildRequest(LeaveRequestStatus.MANAGER_APPROVED)));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(eq(employeeId), eq(leaveTypeId), anyInt()))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(22), BigDecimal.ZERO, BigDecimal.valueOf(5))));
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = useCase.rhApprove(
                new LeaveUseCase.ApproveLeaveRequestCommand(requestId, filialeId, rhId, "OK"));

        assertThat(result.getStatus()).isEqualTo(LeaveRequestStatus.APPROVED);
        assertThat(result.getRhId()).isEqualTo(rhId);

        ArgumentCaptor<LeaveBalance> balanceCaptor = ArgumentCaptor.forClass(LeaveBalance.class);
        verify(leaveBalanceRepository).save(balanceCaptor.capture());
        assertThat(balanceCaptor.getValue().getUsedDays()).isEqualByComparingTo(BigDecimal.valueOf(5));
        assertThat(balanceCaptor.getValue().getPendingDays()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ---- creditBalance ----

    @Test
    @DisplayName("creditBalance — crée un nouveau solde si aucun n'existe pour l'année")
    void creditBalance_createsNewBalanceWhenNoneExists() {
        UUID leaveTypeId2 = UUID.randomUUID();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId2))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(employeeId, leaveTypeId2, 2026))
                .thenReturn(Optional.empty());
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance result = useCase.creditBalance(employeeId, leaveTypeId2, 2026, BigDecimal.valueOf(22), filialeId);

        assertThat(result.getTotalDays()).isEqualByComparingTo(BigDecimal.valueOf(22));
        assertThat(result.getUsedDays()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getPendingDays()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("creditBalance — ajoute au solde existant")
    void creditBalance_addsToExistingBalance() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveTypeRepository.findById(leaveTypeId))
                .thenReturn(Optional.of(buildLeaveType(true, 30)));
        when(leaveBalanceRepository.findByEmployeeAndTypeAndYear(employeeId, leaveTypeId, 2026))
                .thenReturn(Optional.of(buildBalance(BigDecimal.valueOf(10), BigDecimal.ZERO, BigDecimal.ZERO)));
        when(leaveBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance result = useCase.creditBalance(employeeId, leaveTypeId, 2026, BigDecimal.valueOf(5), filialeId);

        assertThat(result.getTotalDays()).isEqualByComparingTo(BigDecimal.valueOf(15));
    }

    @Test
    @DisplayName("creditBalance — lève EmployeeNotFoundException si employé introuvable")
    void creditBalance_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.creditBalance(employeeId, leaveTypeId, 2026, BigDecimal.valueOf(5), filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    // ---- listBalances ----

    @Test
    @DisplayName("listBalances — délègue au port et retourne la liste")
    void listBalances_delegatesToPort() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(leaveBalanceRepository.findByEmployeeAndYear(employeeId, 2026))
                .thenReturn(List.of(buildBalance(BigDecimal.valueOf(22), BigDecimal.ZERO, BigDecimal.ZERO)));

        List<LeaveBalance> result = useCase.listBalances(employeeId, 2026, filialeId);

        assertThat(result).hasSize(1);
        verify(leaveBalanceRepository).findByEmployeeAndYear(employeeId, 2026);
    }

    // ---- listByFiliale ----

    @Test
    @DisplayName("listByFiliale — délègue au port avec les bons filtres")
    void listByFiliale_delegatesToPort() {
        PagedResult<LeaveRequest> pagedResult = new PagedResult<>(List.of(), 0L, 0, 0, 20);
        when(leaveRequestRepository.findByFiliale(eq(filialeId), any(), any(), any(), eq(0), eq(20)))
                .thenReturn(pagedResult);

        LeaveUseCase.LeaveRequestFilter filter =
                new LeaveUseCase.LeaveRequestFilter(null, null, LeaveRequestStatus.PENDING, null, null);
        useCase.listByFiliale(filialeId, filter, 0, 20);

        verify(leaveRequestRepository).findByFiliale(filialeId, LeaveRequestStatus.PENDING, null, null, 0, 20);
    }

    // ---- Builders ----

    private LeaveUseCase.SubmitLeaveRequestCommand validSubmitCommand() {
        return new LeaveUseCase.SubmitLeaveRequestCommand(
                employeeId, filialeId, leaveTypeId,
                startDate, endDate, false, null, "Vacances", null, managerId);
    }

    private Employee buildEmployee() {
        return Employee.builder()
                .id(employeeId).filialeId(filialeId).employeeNumber("MKD-2026-0001")
                .firstName("Ismael").lastName("Koné")
                .hireDate(LocalDate.of(2020, 1, 1))
                .contractType(ContractType.CDI)
                .contractStartDate(LocalDate.of(2020, 1, 1))
                .employmentStatus(EmploymentStatus.ACTIVE)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private LeaveType buildLeaveType(boolean active, Integer maxDaysPerYear) {
        return LeaveType.builder()
                .id(leaveTypeId).code("ANNUEL").label("Congé annuel")
                .paid(true).requiresMedicalCertificate(false)
                .maxDaysPerYear(maxDaysPerYear).defaultDays(22).active(active)
                .build();
    }

    private LeaveRequest buildRequest(LeaveRequestStatus status) {
        return LeaveRequest.builder()
                .id(requestId).employeeId(employeeId).filialeId(filialeId)
                .leaveTypeId(leaveTypeId).startDate(startDate).endDate(endDate)
                .daysCount(BigDecimal.valueOf(5)).halfDay(false)
                .status(status).createdBy(managerId)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private LeaveBalance buildBalance(BigDecimal total, BigDecimal used, BigDecimal pending) {
        return LeaveBalance.builder()
                .id(UUID.randomUUID()).employeeId(employeeId).leaveTypeId(leaveTypeId)
                .year(2026).totalDays(total).usedDays(used).pendingDays(pending)
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
