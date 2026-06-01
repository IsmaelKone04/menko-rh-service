package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.ShiftAssignment;
import com.menko.rh.domain.model.WeeklySchedule;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ScheduleUseCase {

    WeeklySchedule createSchedule(CreateScheduleCommand command);

    WeeklySchedule getById(UUID id, UUID filialeId);

    WeeklySchedule publishSchedule(UUID id, UUID filialeId);

    WeeklySchedule archiveSchedule(UUID id, UUID filialeId);

    PagedResult<WeeklySchedule> listByFiliale(UUID filialeId, ScheduleFilter filter, int page, int size);

    ShiftAssignment assignShift(AssignShiftCommand command);

    void removeAssignment(UUID assignmentId, UUID scheduleId);

    List<ShiftAssignment> getAssignments(UUID scheduleId, UUID filialeId);

    List<ConflictInfo> detectConflicts(UUID scheduleId, UUID filialeId);

    record CreateScheduleCommand(
            UUID      filialeId,
            UUID      departmentId,
            LocalDate weekStart,
            UUID      createdBy
    ) {}

    record AssignShiftCommand(
            UUID      scheduleId,
            UUID      filialeId,
            UUID      employeeId,
            UUID      shiftTypeId,
            LocalDate dayDate,
            String    notes
    ) {}

    record ScheduleFilter(
            UUID      departmentId,
            LocalDate weekStart
    ) {}

    record ConflictInfo(
            UUID      employeeId,
            LocalDate dayDate,
            String    message
    ) {}
}
