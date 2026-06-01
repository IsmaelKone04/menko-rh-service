package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.exception.InsufficientLeaveBalanceException;
import com.menko.rh.domain.exception.LeaveBalanceNotFoundException;
import com.menko.rh.domain.exception.LeaveRequestNotFoundException;
import com.menko.rh.domain.exception.LeaveRequestOverlapException;
import com.menko.rh.domain.exception.LeaveTypeNotFoundException;
import com.menko.rh.domain.model.LeaveBalance;
import com.menko.rh.domain.model.LeaveRequest;
import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.domain.model.LeaveType;
import com.menko.rh.domain.port.in.LeaveUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import com.menko.rh.domain.port.out.LeaveBalanceRepositoryPort;
import com.menko.rh.domain.port.out.LeaveRequestRepositoryPort;
import com.menko.rh.domain.port.out.LeaveTypeRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveUseCaseImpl implements LeaveUseCase {

    private final LeaveRequestRepositoryPort leaveRequestRepository;
    private final LeaveTypeRepositoryPort    leaveTypeRepository;
    private final LeaveBalanceRepositoryPort leaveBalanceRepository;
    private final HolidayRepositoryPort      holidayRepository;
    private final EmployeeRepositoryPort     employeeRepository;

    @Override
    @Transactional
    public LeaveRequest submitRequest(SubmitLeaveRequestCommand command) {
        employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        LeaveType leaveType = leaveTypeRepository.findById(command.leaveTypeId())
                .orElseThrow(() -> new LeaveTypeNotFoundException(command.leaveTypeId()));

        if (!leaveType.isActive()) {
            throw new IllegalArgumentException("Le type de congé est inactif : " + leaveType.getCode());
        }

        if (command.endDate().isBefore(command.startDate())) {
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début");
        }

        if (command.halfDay() && (command.halfDayPeriod() == null ||
                (!command.halfDayPeriod().equals("AM") && !command.halfDayPeriod().equals("PM")))) {
            throw new IllegalArgumentException("La période demi-journée doit être 'AM' ou 'PM'");
        }

        if (leaveRequestRepository.existsOverlap(command.employeeId(),
                command.startDate(), command.endDate(), null)) {
            throw new LeaveRequestOverlapException(command.startDate(), command.endDate());
        }

        BigDecimal daysCount = command.halfDay()
                ? BigDecimal.valueOf(0.5)
                : BigDecimal.valueOf(holidayRepository.countWorkingDays(
                        command.filialeId(), command.startDate(), command.endDate()));

        if (daysCount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("La période sélectionnée ne contient aucun jour ouvrable");
        }

        if (leaveType.getMaxDaysPerYear() != null) {
            int year = command.startDate().getYear();
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeAndTypeAndYear(command.employeeId(), command.leaveTypeId(), year)
                    .orElseThrow(() -> new LeaveBalanceNotFoundException(
                            command.employeeId(), command.leaveTypeId(), year));

            BigDecimal available = balance.getTotalDays()
                    .subtract(balance.getUsedDays())
                    .subtract(balance.getPendingDays());

            if (available.compareTo(daysCount) < 0) {
                throw new InsufficientLeaveBalanceException(daysCount, available);
            }

            leaveBalanceRepository.save(balance.toBuilder()
                    .pendingDays(balance.getPendingDays().add(daysCount))
                    .updatedAt(LocalDateTime.now())
                    .build());
        }

        LocalDateTime now = LocalDateTime.now();
        LeaveRequest saved = leaveRequestRepository.save(LeaveRequest.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .leaveTypeId(command.leaveTypeId())
                .startDate(command.startDate())
                .endDate(command.endDate())
                .daysCount(daysCount)
                .halfDay(command.halfDay())
                .halfDayPeriod(command.halfDayPeriod())
                .reason(command.reason())
                .status(LeaveRequestStatus.PENDING)
                .attachmentPath(command.attachmentPath())
                .createdBy(command.createdBy())
                .createdAt(now)
                .updatedAt(now)
                .build());

        log.info("Demande de congé soumise : id={}, employeeId={}, type={}, du {} au {}",
                saved.getId(), command.employeeId(), leaveType.getCode(),
                command.startDate(), command.endDate());
        return saved;
    }

    @Override
    @Transactional
    public void cancelRequest(UUID requestId, UUID employeeId, UUID filialeId) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .filter(r -> r.getEmployeeId().equals(employeeId) && r.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new LeaveRequestNotFoundException(requestId));

        if (request.getStatus() == LeaveRequestStatus.APPROVED
                || request.getStatus() == LeaveRequestStatus.REJECTED
                || request.getStatus() == LeaveRequestStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Impossible d'annuler une demande avec le statut : " + request.getStatus());
        }

        returnPendingDays(request);

        leaveRequestRepository.save(request.toBuilder()
                .status(LeaveRequestStatus.CANCELLED)
                .updatedAt(LocalDateTime.now())
                .build());

        log.info("Demande de congé annulée : id={}, employeeId={}", requestId, employeeId);
    }

    @Override
    @Transactional
    public LeaveRequest managerApprove(ApproveLeaveRequestCommand command) {
        LeaveRequest request = findInFiliale(command.requestId(), command.filialeId());

        if (request.getStatus() != LeaveRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Seules les demandes PENDING peuvent être approuvées par un manager");
        }

        return leaveRequestRepository.save(request.toBuilder()
                .status(LeaveRequestStatus.MANAGER_APPROVED)
                .managerId(command.approverId())
                .managerComment(command.comment())
                .managerValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public LeaveRequest managerReject(RejectLeaveRequestCommand command) {
        LeaveRequest request = findInFiliale(command.requestId(), command.filialeId());

        if (request.getStatus() != LeaveRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Seules les demandes PENDING peuvent être refusées par un manager");
        }

        returnPendingDays(request);

        return leaveRequestRepository.save(request.toBuilder()
                .status(LeaveRequestStatus.REJECTED)
                .managerId(command.rejecterId())
                .managerComment(command.comment())
                .managerValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public LeaveRequest rhApprove(ApproveLeaveRequestCommand command) {
        LeaveRequest request = findInFiliale(command.requestId(), command.filialeId());

        if (request.getStatus() != LeaveRequestStatus.MANAGER_APPROVED) {
            throw new IllegalStateException(
                    "Seules les demandes MANAGER_APPROVED peuvent être approuvées par le RH");
        }

        moveBalanceToUsed(request);

        return leaveRequestRepository.save(request.toBuilder()
                .status(LeaveRequestStatus.APPROVED)
                .rhId(command.approverId())
                .rhComment(command.comment())
                .rhValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public LeaveRequest rhReject(RejectLeaveRequestCommand command) {
        LeaveRequest request = findInFiliale(command.requestId(), command.filialeId());

        if (request.getStatus() != LeaveRequestStatus.MANAGER_APPROVED) {
            throw new IllegalStateException(
                    "Seules les demandes MANAGER_APPROVED peuvent être refusées par le RH");
        }

        returnPendingDays(request);

        return leaveRequestRepository.save(request.toBuilder()
                .status(LeaveRequestStatus.REJECTED)
                .rhId(command.rejecterId())
                .rhComment(command.comment())
                .rhValidatedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveRequest getById(UUID requestId, UUID filialeId) {
        return findInFiliale(requestId, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<LeaveRequest> listByEmployee(UUID employeeId, UUID filialeId,
                                                    LeaveRequestFilter filter, int page, int size) {
        return leaveRequestRepository.findByEmployee(
                employeeId, filialeId,
                filter.status(), filter.dateFrom(), filter.dateTo(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<LeaveRequest> listByFiliale(UUID filialeId,
                                                   LeaveRequestFilter filter, int page, int size) {
        return leaveRequestRepository.findByFiliale(
                filialeId,
                filter.status(), filter.dateFrom(), filter.dateTo(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<LeaveRequest> listPendingForManager(UUID managerId, UUID filialeId,
                                                           int page, int size) {
        return leaveRequestRepository.findPendingForManager(managerId, filialeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveBalance getBalance(UUID employeeId, UUID leaveTypeId, int year, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
        return leaveBalanceRepository
                .findByEmployeeAndTypeAndYear(employeeId, leaveTypeId, year)
                .orElseThrow(() -> new LeaveBalanceNotFoundException(employeeId, leaveTypeId, year));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveBalance> listBalances(UUID employeeId, int year, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
        return leaveBalanceRepository.findByEmployeeAndYear(employeeId, year);
    }

    @Override
    @Transactional
    public LeaveBalance creditBalance(UUID employeeId, UUID leaveTypeId, int year,
                                      BigDecimal days, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new LeaveTypeNotFoundException(leaveTypeId));

        LocalDateTime now = LocalDateTime.now();

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeAndTypeAndYear(employeeId, leaveTypeId, year)
                .map(b -> b.toBuilder()
                        .totalDays(b.getTotalDays().add(days))
                        .updatedAt(now)
                        .build())
                .orElse(LeaveBalance.builder()
                        .id(UUID.randomUUID())
                        .employeeId(employeeId)
                        .leaveTypeId(leaveTypeId)
                        .year(year)
                        .totalDays(days)
                        .usedDays(BigDecimal.ZERO)
                        .pendingDays(BigDecimal.ZERO)
                        .updatedAt(now)
                        .build());

        LeaveBalance saved = leaveBalanceRepository.save(balance);
        log.info("Solde congé crédité : employeeId={}, leaveTypeId={}, year={}, jours={}",
                employeeId, leaveTypeId, year, days);
        return saved;
    }

    // ---- Helpers ----

    private LeaveRequest findInFiliale(UUID requestId, UUID filialeId) {
        return leaveRequestRepository.findById(requestId)
                .filter(r -> r.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new LeaveRequestNotFoundException(requestId));
    }

    private void returnPendingDays(LeaveRequest request) {
        leaveTypeRepository.findById(request.getLeaveTypeId())
                .filter(lt -> lt.getMaxDaysPerYear() != null)
                .ifPresent(lt -> {
                    int year = request.getStartDate().getYear();
                    leaveBalanceRepository.findByEmployeeAndTypeAndYear(
                            request.getEmployeeId(), request.getLeaveTypeId(), year)
                            .ifPresent(balance -> leaveBalanceRepository.save(
                                    balance.toBuilder()
                                            .pendingDays(balance.getPendingDays().subtract(request.getDaysCount()))
                                            .updatedAt(LocalDateTime.now())
                                            .build()));
                });
    }

    private void moveBalanceToUsed(LeaveRequest request) {
        leaveTypeRepository.findById(request.getLeaveTypeId())
                .filter(lt -> lt.getMaxDaysPerYear() != null)
                .ifPresent(lt -> {
                    int year = request.getStartDate().getYear();
                    leaveBalanceRepository.findByEmployeeAndTypeAndYear(
                            request.getEmployeeId(), request.getLeaveTypeId(), year)
                            .ifPresent(balance -> leaveBalanceRepository.save(
                                    balance.toBuilder()
                                            .usedDays(balance.getUsedDays().add(request.getDaysCount()))
                                            .pendingDays(balance.getPendingDays().subtract(request.getDaysCount()))
                                            .updatedAt(LocalDateTime.now())
                                            .build()));
                });
    }
}
