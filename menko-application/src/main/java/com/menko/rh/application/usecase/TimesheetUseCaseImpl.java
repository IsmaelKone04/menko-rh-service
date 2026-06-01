package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.exception.OvertimeRequestNotFoundException;
import com.menko.rh.domain.exception.TimesheetNotFoundException;
import com.menko.rh.domain.model.OvertimeRequest;
import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.domain.model.Timesheet;
import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.domain.port.in.TimesheetUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import com.menko.rh.domain.port.out.OvertimeRequestRepositoryPort;
import com.menko.rh.domain.port.out.TimesheetRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimesheetUseCaseImpl implements TimesheetUseCase {

    private final TimesheetRepositoryPort      timesheetRepository;
    private final OvertimeRequestRepositoryPort overtimeRepository;
    private final HolidayRepositoryPort        holidayRepository;
    private final EmployeeRepositoryPort       employeeRepository;

    @Override
    @Transactional
    public Timesheet checkIn(CheckInCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());

        LocalDate date = command.checkIn().toLocalDate();
        Optional<Timesheet> existing = timesheetRepository.findByEmployeeAndDate(command.employeeId(), date);

        if (existing.isPresent() && existing.get().getCheckIn() != null) {
            throw new IllegalStateException("L'employé a déjà pointé son arrivée pour le " + date);
        }

        LocalDateTime now = LocalDateTime.now();

        if (existing.isPresent()) {
            Timesheet ts = existing.get();
            int lateMinutes = computeLateMinutes(ts.getPlannedCheckIn(), command.checkIn().toLocalTime());
            TimesheetStatus status = lateMinutes > 0 ? TimesheetStatus.LATE : TimesheetStatus.PRESENT;
            return timesheetRepository.save(ts.toBuilder()
                    .checkIn(command.checkIn())
                    .lateMinutes(lateMinutes)
                    .status(status)
                    .updatedAt(now)
                    .build());
        }

        boolean isHoliday = holidayRepository.isHoliday(command.filialeId(), date);
        TimesheetStatus status = isHoliday ? TimesheetStatus.HOLIDAY : TimesheetStatus.PRESENT;

        Timesheet timesheet = Timesheet.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .date(date)
                .checkIn(command.checkIn())
                .breakDurationMinutes(60)
                .lateMinutes(0)
                .overtimeMinutes(0)
                .status(status)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Timesheet saved = timesheetRepository.save(timesheet);
        log.info("Check-in enregistré : employeeId={}, date={}, heure={}", command.employeeId(), date, command.checkIn());
        return saved;
    }

    @Override
    @Transactional
    public Timesheet checkOut(CheckOutCommand command) {
        Timesheet existing = timesheetRepository.findByEmployeeAndDate(command.employeeId(), command.date())
                .orElseThrow(() -> new TimesheetNotFoundException(command.employeeId(), command.date()));

        if (existing.getCheckIn() == null) {
            throw new IllegalStateException("Impossible de pointer la sortie sans avoir pointé l'arrivée");
        }
        if (existing.getCheckOut() != null) {
            throw new IllegalStateException("L'employé a déjà pointé sa sortie pour le " + command.date());
        }

        long totalMinutes = Duration.between(existing.getCheckIn(), command.checkOut()).toMinutes();
        int workedMinutes = (int) Math.max(0, totalMinutes - existing.getBreakDurationMinutes());
        int overtimeMinutes = computeOvertimeMinutes(existing, workedMinutes);

        Timesheet updated = existing.toBuilder()
                .checkOut(command.checkOut())
                .workedMinutes(workedMinutes)
                .overtimeMinutes(overtimeMinutes)
                .updatedAt(LocalDateTime.now())
                .build();

        Timesheet saved = timesheetRepository.save(updated);
        log.info("Check-out enregistré : employeeId={}, date={}, workedMin={}", command.employeeId(), command.date(), workedMinutes);
        return saved;
    }

    @Override
    @Transactional
    public Timesheet upsertTimesheet(UpsertTimesheetCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());

        LocalDateTime now = LocalDateTime.now();
        Optional<Timesheet> existing = timesheetRepository.findByEmployeeAndDate(command.employeeId(), command.date());

        Timesheet timesheet;
        if (existing.isPresent()) {
            timesheet = existing.get().toBuilder()
                    .checkIn(command.checkIn())
                    .checkOut(command.checkOut())
                    .status(command.status())
                    .leaveRequestId(command.leaveRequestId())
                    .notes(command.notes())
                    .workedMinutes(computeWorkedMinutes(command.checkIn(), command.checkOut(), existing.get().getBreakDurationMinutes()))
                    .updatedAt(now)
                    .build();
        } else {
            timesheet = Timesheet.builder()
                    .id(UUID.randomUUID())
                    .employeeId(command.employeeId())
                    .filialeId(command.filialeId())
                    .date(command.date())
                    .checkIn(command.checkIn())
                    .checkOut(command.checkOut())
                    .breakDurationMinutes(60)
                    .workedMinutes(computeWorkedMinutes(command.checkIn(), command.checkOut(), 60))
                    .lateMinutes(0)
                    .overtimeMinutes(0)
                    .status(command.status() != null ? command.status() : TimesheetStatus.PRESENT)
                    .leaveRequestId(command.leaveRequestId())
                    .notes(command.notes())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
        }

        return timesheetRepository.save(timesheet);
    }

    @Override
    @Transactional(readOnly = true)
    public Timesheet getByEmployeeAndDate(UUID employeeId, LocalDate date, UUID filialeId) {
        validateEmployee(employeeId, filialeId);
        return timesheetRepository.findByEmployeeAndDate(employeeId, date)
                .orElseThrow(() -> new TimesheetNotFoundException(employeeId, date));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Timesheet> listByEmployee(UUID employeeId, UUID filialeId,
                                                  TimesheetFilter filter, int page, int size) {
        validateEmployee(employeeId, filialeId);
        return timesheetRepository.findByEmployee(
                employeeId, filialeId,
                filter.status(), filter.dateFrom(), filter.dateTo(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Timesheet> listByFiliale(UUID filialeId,
                                                 TimesheetFilter filter, int page, int size) {
        return timesheetRepository.findByFiliale(
                filialeId,
                filter.status(), filter.dateFrom(), filter.dateTo(),
                page, size);
    }

    @Override
    @Transactional
    public OvertimeRequest submitOvertimeRequest(SubmitOvertimeCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());

        if (command.plannedHours().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Les heures supplémentaires doivent être positives");
        }

        LocalDateTime now = LocalDateTime.now();
        OvertimeRequest request = OvertimeRequest.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .date(command.date())
                .plannedHours(command.plannedHours())
                .reason(command.reason())
                .status(OvertimeStatus.PENDING)
                .createdBy(command.createdBy())
                .createdAt(now)
                .updatedAt(now)
                .build();

        OvertimeRequest saved = overtimeRepository.save(request);
        log.info("Demande d'heures supplémentaires soumise : id={}, employeeId={}, date={}, heures={}",
                saved.getId(), command.employeeId(), command.date(), command.plannedHours());
        return saved;
    }

    @Override
    @Transactional
    public OvertimeRequest approveOvertime(ApproveOvertimeCommand command) {
        OvertimeRequest request = findOvertimeInFiliale(command.overtimeRequestId(), command.filialeId());

        if (request.getStatus() != OvertimeStatus.PENDING) {
            throw new IllegalStateException("Seules les demandes PENDING peuvent être approuvées");
        }

        return overtimeRepository.save(request.toBuilder()
                .status(OvertimeStatus.APPROVED)
                .managerId(command.managerId())
                .actualHours(command.actualHours())
                .managerComment(command.comment())
                .validatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public OvertimeRequest rejectOvertime(RejectOvertimeCommand command) {
        OvertimeRequest request = findOvertimeInFiliale(command.overtimeRequestId(), command.filialeId());

        if (request.getStatus() != OvertimeStatus.PENDING) {
            throw new IllegalStateException("Seules les demandes PENDING peuvent être refusées");
        }

        return overtimeRepository.save(request.toBuilder()
                .status(OvertimeStatus.REJECTED)
                .managerId(command.managerId())
                .managerComment(command.comment())
                .validatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public OvertimeRequest getOvertimeById(UUID overtimeRequestId, UUID filialeId) {
        return findOvertimeInFiliale(overtimeRequestId, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<OvertimeRequest> listOvertimeByFiliale(UUID filialeId, OvertimeStatus status,
                                                              int page, int size) {
        return overtimeRepository.findByFiliale(filialeId, status, page, size);
    }

    // ---- Helpers ----

    private void validateEmployee(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
    }

    private OvertimeRequest findOvertimeInFiliale(UUID overtimeRequestId, UUID filialeId) {
        return overtimeRepository.findById(overtimeRequestId)
                .filter(r -> r.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new OvertimeRequestNotFoundException(overtimeRequestId));
    }

    private int computeLateMinutes(LocalTime plannedCheckIn, LocalTime actualCheckIn) {
        if (plannedCheckIn == null || actualCheckIn == null) return 0;
        if (actualCheckIn.isAfter(plannedCheckIn)) {
            return (int) Duration.between(plannedCheckIn, actualCheckIn).toMinutes();
        }
        return 0;
    }

    private int computeOvertimeMinutes(Timesheet ts, int workedMinutes) {
        if (ts.getPlannedCheckIn() == null || ts.getPlannedCheckOut() == null) return 0;
        int plannedNet = (int) Duration.between(ts.getPlannedCheckIn(), ts.getPlannedCheckOut()).toMinutes()
                - ts.getBreakDurationMinutes();
        return Math.max(0, workedMinutes - plannedNet);
    }

    private Integer computeWorkedMinutes(LocalDateTime checkIn, LocalDateTime checkOut, int breakMinutes) {
        if (checkIn == null || checkOut == null) return null;
        long total = Duration.between(checkIn, checkOut).toMinutes();
        return (int) Math.max(0, total - breakMinutes);
    }
}
