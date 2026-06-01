package com.menko.rh;

import com.menko.rh.application.usecase.TimesheetUseCaseImpl;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.exception.OvertimeRequestNotFoundException;
import com.menko.rh.domain.exception.TimesheetNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.TimesheetUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import com.menko.rh.domain.port.out.OvertimeRequestRepositoryPort;
import com.menko.rh.domain.port.out.TimesheetRepositoryPort;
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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — TimesheetUseCaseImpl")
class TimesheetUseCaseImplTest {

    @Mock private TimesheetRepositoryPort       timesheetRepository;
    @Mock private OvertimeRequestRepositoryPort overtimeRepository;
    @Mock private HolidayRepositoryPort         holidayRepository;
    @Mock private EmployeeRepositoryPort        employeeRepository;

    private TimesheetUseCaseImpl useCase;

    private final UUID filialeId  = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID managerId  = UUID.randomUUID();
    private final UUID overtimeId = UUID.randomUUID();

    private final LocalDate     today       = LocalDate.of(2026, 6, 2);
    private final LocalDateTime checkInTime = LocalDateTime.of(2026, 6, 2, 8, 30);

    @BeforeEach
    void setUp() {
        useCase = new TimesheetUseCaseImpl(timesheetRepository, overtimeRepository, holidayRepository, employeeRepository);
    }

    // ---- checkIn ----

    @Test
    @DisplayName("checkIn — lève EmployeeNotFoundException si employé introuvable dans la filiale")
    void checkIn_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.checkIn(new TimesheetUseCase.CheckInCommand(employeeId, filialeId, checkInTime)))
                .isInstanceOf(EmployeeNotFoundException.class);

        verifyNoInteractions(timesheetRepository);
    }

    @Test
    @DisplayName("checkIn — lève IllegalStateException si l'employé a déjà pointé aujourd'hui")
    void checkIn_throwsWhenAlreadyCheckedIn() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        Timesheet existing = buildTimesheet(today, checkInTime, null);
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.checkIn(new TimesheetUseCase.CheckInCommand(employeeId, filialeId, checkInTime)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("déjà pointé");
    }

    @Test
    @DisplayName("checkIn — crée une nouvelle feuille de temps pour un nouveau jour")
    void checkIn_createsNewTimesheetForNewDay() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.empty());
        when(holidayRepository.isHoliday(filialeId, today)).thenReturn(false);
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Timesheet result = useCase.checkIn(new TimesheetUseCase.CheckInCommand(employeeId, filialeId, checkInTime));

        assertThat(result.getCheckIn()).isEqualTo(checkInTime);
        assertThat(result.getStatus()).isEqualTo(TimesheetStatus.PRESENT);
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getId()).isNotNull();
    }

    @Test
    @DisplayName("checkIn — applique le statut HOLIDAY si la date est un jour férié")
    void checkIn_setsHolidayStatusOnHoliday() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.empty());
        when(holidayRepository.isHoliday(filialeId, today)).thenReturn(true);
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Timesheet result = useCase.checkIn(new TimesheetUseCase.CheckInCommand(employeeId, filialeId, checkInTime));

        assertThat(result.getStatus()).isEqualTo(TimesheetStatus.HOLIDAY);
    }

    @Test
    @DisplayName("checkIn — applique le statut LATE si arrivée après l'heure planifiée")
    void checkIn_setsLateStatusWhenArrivingLate() {
        LocalTime planned = LocalTime.of(8, 0);
        Timesheet existingWithPlanned = Timesheet.builder()
                .id(UUID.randomUUID()).employeeId(employeeId).filialeId(filialeId)
                .date(today).checkIn(null).plannedCheckIn(planned)
                .breakDurationMinutes(60).lateMinutes(0).overtimeMinutes(0)
                .status(TimesheetStatus.PRESENT)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(existingWithPlanned));
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime lateArrival = LocalDateTime.of(2026, 6, 2, 8, 35);
        Timesheet result = useCase.checkIn(new TimesheetUseCase.CheckInCommand(employeeId, filialeId, lateArrival));

        assertThat(result.getStatus()).isEqualTo(TimesheetStatus.LATE);
        assertThat(result.getLateMinutes()).isEqualTo(35);
    }

    // ---- checkOut ----

    @Test
    @DisplayName("checkOut — lève TimesheetNotFoundException si aucun pointage pour le jour")
    void checkOut_throwsWhenNoTimesheetForDay() {
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.checkOut(
                new TimesheetUseCase.CheckOutCommand(employeeId, filialeId, today, LocalDateTime.of(2026, 6, 2, 17, 30))))
                .isInstanceOf(TimesheetNotFoundException.class);
    }

    @Test
    @DisplayName("checkOut — lève IllegalStateException si aucun check-in enregistré")
    void checkOut_throwsWhenNoCheckIn() {
        Timesheet ts = buildTimesheet(today, null, null);
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(ts));

        assertThatThrownBy(() -> useCase.checkOut(
                new TimesheetUseCase.CheckOutCommand(employeeId, filialeId, today, LocalDateTime.of(2026, 6, 2, 17, 30))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("arrivée");
    }

    @Test
    @DisplayName("checkOut — lève IllegalStateException si déjà sorti")
    void checkOut_throwsWhenAlreadyCheckedOut() {
        LocalDateTime checkOut = LocalDateTime.of(2026, 6, 2, 17, 0);
        Timesheet ts = buildTimesheet(today, checkInTime, checkOut);
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(ts));

        assertThatThrownBy(() -> useCase.checkOut(
                new TimesheetUseCase.CheckOutCommand(employeeId, filialeId, today, LocalDateTime.of(2026, 6, 2, 18, 0))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("déjà pointé");
    }

    @Test
    @DisplayName("checkOut — calcule les minutes travaillées en soustrayant la pause")
    void checkOut_computesWorkedMinutesWithBreak() {
        Timesheet ts = buildTimesheet(today, checkInTime, null);
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(ts));
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime checkOut = LocalDateTime.of(2026, 6, 2, 17, 30);
        Timesheet result = useCase.checkOut(
                new TimesheetUseCase.CheckOutCommand(employeeId, filialeId, today, checkOut));

        // 8h30 -> 17h30 = 540 min total - 60 min pause = 480 min travaillés
        assertThat(result.getWorkedMinutes()).isEqualTo(480);
        assertThat(result.getCheckOut()).isEqualTo(checkOut);
    }

    // ---- upsertTimesheet ----

    @Test
    @DisplayName("upsertTimesheet — crée une nouvelle feuille si aucune n'existe")
    void upsertTimesheet_createsNewWhenAbsent() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.empty());
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TimesheetUseCase.UpsertTimesheetCommand cmd = new TimesheetUseCase.UpsertTimesheetCommand(
                employeeId, filialeId, today, checkInTime,
                LocalDateTime.of(2026, 6, 2, 17, 30),
                TimesheetStatus.PRESENT, null, "Note RH", UUID.randomUUID());

        Timesheet result = useCase.upsertTimesheet(cmd);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(TimesheetStatus.PRESENT);
        assertThat(result.getWorkedMinutes()).isEqualTo(480);
    }

    @Test
    @DisplayName("upsertTimesheet — met à jour la feuille existante")
    void upsertTimesheet_updatesExistingTimesheet() {
        Timesheet existing = buildTimesheet(today, null, null);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(timesheetRepository.findByEmployeeAndDate(employeeId, today))
                .thenReturn(Optional.of(existing));
        when(timesheetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TimesheetUseCase.UpsertTimesheetCommand cmd = new TimesheetUseCase.UpsertTimesheetCommand(
                employeeId, filialeId, today, checkInTime,
                LocalDateTime.of(2026, 6, 2, 17, 30),
                TimesheetStatus.PRESENT, null, "Correction", UUID.randomUUID());

        useCase.upsertTimesheet(cmd);

        ArgumentCaptor<Timesheet> captor = ArgumentCaptor.forClass(Timesheet.class);
        verify(timesheetRepository).save(captor.capture());
        assertThat(captor.getValue().getNotes()).isEqualTo("Correction");
    }

    // ---- submitOvertimeRequest ----

    @Test
    @DisplayName("submitOvertimeRequest — lève EmployeeNotFoundException si employé introuvable")
    void submitOvertimeRequest_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.submitOvertimeRequest(
                new TimesheetUseCase.SubmitOvertimeCommand(
                        employeeId, filialeId, today, BigDecimal.valueOf(2), "Urgence", managerId)))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("submitOvertimeRequest — crée la demande avec statut PENDING")
    void submitOvertimeRequest_createsPendingRequest() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(overtimeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = useCase.submitOvertimeRequest(
                new TimesheetUseCase.SubmitOvertimeCommand(
                        employeeId, filialeId, today, BigDecimal.valueOf(3), "Urgence projet", managerId));

        assertThat(result.getStatus()).isEqualTo(OvertimeStatus.PENDING);
        assertThat(result.getPlannedHours()).isEqualByComparingTo(BigDecimal.valueOf(3));
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
        assertThat(result.getId()).isNotNull();
    }

    // ---- approveOvertime ----

    @Test
    @DisplayName("approveOvertime — lève OvertimeRequestNotFoundException si demande introuvable dans la filiale")
    void approveOvertime_throwsWhenNotFound() {
        when(overtimeRepository.findById(overtimeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.approveOvertime(
                new TimesheetUseCase.ApproveOvertimeCommand(
                        overtimeId, filialeId, managerId, BigDecimal.valueOf(2.5), "OK")))
                .isInstanceOf(OvertimeRequestNotFoundException.class);
    }

    @Test
    @DisplayName("approveOvertime — lève IllegalStateException si demande n'est pas PENDING")
    void approveOvertime_throwsWhenNotPending() {
        when(overtimeRepository.findById(overtimeId))
                .thenReturn(Optional.of(buildOvertimeRequest(OvertimeStatus.APPROVED)));

        assertThatThrownBy(() -> useCase.approveOvertime(
                new TimesheetUseCase.ApproveOvertimeCommand(
                        overtimeId, filialeId, managerId, BigDecimal.valueOf(2.5), "OK")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    @DisplayName("approveOvertime — passe en APPROVED avec les heures réelles")
    void approveOvertime_setsApprovedWithActualHours() {
        when(overtimeRepository.findById(overtimeId))
                .thenReturn(Optional.of(buildOvertimeRequest(OvertimeStatus.PENDING)));
        when(overtimeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = useCase.approveOvertime(
                new TimesheetUseCase.ApproveOvertimeCommand(
                        overtimeId, filialeId, managerId, BigDecimal.valueOf(2.5), "Validé"));

        assertThat(result.getStatus()).isEqualTo(OvertimeStatus.APPROVED);
        assertThat(result.getActualHours()).isEqualByComparingTo(BigDecimal.valueOf(2.5));
        assertThat(result.getManagerId()).isEqualTo(managerId);
        assertThat(result.getValidatedAt()).isNotNull();
    }

    // ---- rejectOvertime ----

    @Test
    @DisplayName("rejectOvertime — lève IllegalStateException si demande n'est pas PENDING")
    void rejectOvertime_throwsWhenNotPending() {
        when(overtimeRepository.findById(overtimeId))
                .thenReturn(Optional.of(buildOvertimeRequest(OvertimeStatus.REJECTED)));

        assertThatThrownBy(() -> useCase.rejectOvertime(
                new TimesheetUseCase.RejectOvertimeCommand(overtimeId, filialeId, managerId, "Non justifié")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("rejectOvertime — passe en REJECTED avec le commentaire")
    void rejectOvertime_setsRejectedWithComment() {
        when(overtimeRepository.findById(overtimeId))
                .thenReturn(Optional.of(buildOvertimeRequest(OvertimeStatus.PENDING)));
        when(overtimeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OvertimeRequest result = useCase.rejectOvertime(
                new TimesheetUseCase.RejectOvertimeCommand(overtimeId, filialeId, managerId, "Non justifié"));

        assertThat(result.getStatus()).isEqualTo(OvertimeStatus.REJECTED);
        assertThat(result.getManagerComment()).isEqualTo("Non justifié");
    }

    // ---- listByFiliale ----

    @Test
    @DisplayName("listByFiliale — délègue au port avec les bons paramètres")
    void listByFiliale_delegatesToPort() {
        PagedResult<Timesheet> pagedResult = new PagedResult<>(List.of(), 0L, 0, 0, 20);
        when(timesheetRepository.findByFiliale(eq(filialeId), any(), any(), any(), eq(0), eq(20)))
                .thenReturn(pagedResult);

        TimesheetUseCase.TimesheetFilter filter =
                new TimesheetUseCase.TimesheetFilter(TimesheetStatus.PRESENT, null, null, null);
        useCase.listByFiliale(filialeId, filter, 0, 20);

        verify(timesheetRepository).findByFiliale(filialeId, TimesheetStatus.PRESENT, null, null, 0, 20);
    }

    // ---- Builders ----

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

    private Timesheet buildTimesheet(LocalDate date, LocalDateTime checkIn, LocalDateTime checkOut) {
        return Timesheet.builder()
                .id(UUID.randomUUID()).employeeId(employeeId).filialeId(filialeId)
                .date(date).checkIn(checkIn).checkOut(checkOut)
                .breakDurationMinutes(60).lateMinutes(0).overtimeMinutes(0)
                .status(TimesheetStatus.PRESENT)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private OvertimeRequest buildOvertimeRequest(OvertimeStatus status) {
        return OvertimeRequest.builder()
                .id(overtimeId).employeeId(employeeId).filialeId(filialeId)
                .date(today).plannedHours(BigDecimal.valueOf(3))
                .reason("Urgence").status(status).createdBy(managerId)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }
}
