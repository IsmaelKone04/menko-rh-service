package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Timesheet;
import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.domain.port.out.TimesheetRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.TimesheetJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.TimesheetJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TimesheetRepositoryAdapter implements TimesheetRepositoryPort {

    private final TimesheetJpaRepository timesheetJpaRepository;

    @Override
    public Timesheet save(Timesheet timesheet) {
        return toDomain(timesheetJpaRepository.save(toEntity(timesheet)));
    }

    @Override
    public Optional<Timesheet> findById(UUID id) {
        return timesheetJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Timesheet> findByEmployeeAndDate(UUID employeeId, LocalDate date) {
        return timesheetJpaRepository.findByEmployeeIdAndDate(employeeId, date).map(this::toDomain);
    }

    @Override
    public PagedResult<Timesheet> findByEmployee(UUID employeeId, UUID filialeId,
                                                  TimesheetStatus status,
                                                  LocalDate dateFrom, LocalDate dateTo,
                                                  int page, int size) {
        Page<TimesheetJpaEntity> result = timesheetJpaRepository.findByEmployee(
                employeeId, filialeId, status, dateFrom, dateTo,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date")));
        return toPagedResult(result, page, size);
    }

    @Override
    public PagedResult<Timesheet> findByFiliale(UUID filialeId,
                                                 TimesheetStatus status,
                                                 LocalDate dateFrom, LocalDate dateTo,
                                                 int page, int size) {
        Page<TimesheetJpaEntity> result = timesheetJpaRepository.findByFiliale(
                filialeId, status, dateFrom, dateTo,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date")));
        return toPagedResult(result, page, size);
    }

    // ---- Mappers ----

    private Timesheet toDomain(TimesheetJpaEntity e) {
        return Timesheet.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .date(e.getDate())
                .checkIn(e.getCheckIn())
                .checkOut(e.getCheckOut())
                .plannedCheckIn(e.getPlannedCheckIn())
                .plannedCheckOut(e.getPlannedCheckOut())
                .breakDurationMinutes(e.getBreakDurationMinutes())
                .workedMinutes(e.getWorkedMinutes())
                .lateMinutes(e.getLateMinutes())
                .overtimeMinutes(e.getOvertimeMinutes())
                .status(e.getStatus())
                .leaveRequestId(e.getLeaveRequestId())
                .notes(e.getNotes())
                .validatedBy(e.getValidatedBy())
                .validatedAt(e.getValidatedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private TimesheetJpaEntity toEntity(Timesheet t) {
        return TimesheetJpaEntity.builder()
                .id(t.getId())
                .employeeId(t.getEmployeeId())
                .filialeId(t.getFilialeId())
                .date(t.getDate())
                .checkIn(t.getCheckIn())
                .checkOut(t.getCheckOut())
                .plannedCheckIn(t.getPlannedCheckIn())
                .plannedCheckOut(t.getPlannedCheckOut())
                .breakDurationMinutes(t.getBreakDurationMinutes())
                .workedMinutes(t.getWorkedMinutes())
                .lateMinutes(t.getLateMinutes())
                .overtimeMinutes(t.getOvertimeMinutes())
                .status(t.getStatus())
                .leaveRequestId(t.getLeaveRequestId())
                .notes(t.getNotes())
                .validatedBy(t.getValidatedBy())
                .validatedAt(t.getValidatedAt())
                .build();
    }

    private PagedResult<Timesheet> toPagedResult(Page<TimesheetJpaEntity> page, int pageNum, int size) {
        return new PagedResult<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                pageNum, size);
    }
}
