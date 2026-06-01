package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.ShiftAssignment;
import com.menko.rh.domain.model.WeeklySchedule;
import com.menko.rh.domain.port.in.ScheduleUseCase.ScheduleFilter;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleRepository {
    WeeklySchedule saveSchedule(WeeklySchedule schedule);
    Optional<WeeklySchedule> findScheduleById(UUID id);
    PagedResult<WeeklySchedule> findSchedulesByFiliale(UUID filialeId, ScheduleFilter filter, int page, int size);
    boolean scheduleExistsForWeek(UUID filialeId, UUID departmentId, LocalDate weekStart);

    ShiftAssignment saveAssignment(ShiftAssignment assignment);
    Optional<ShiftAssignment> findAssignmentById(UUID id);
    List<ShiftAssignment> findAssignmentsBySchedule(UUID scheduleId);
    boolean assignmentExistsForEmployeeAndDay(UUID scheduleId, UUID employeeId, LocalDate dayDate);
    void deleteAssignment(UUID assignmentId);
}
