package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.OvertimeRequest;
import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.domain.model.Timesheet;
import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public interface TimesheetUseCase {

    record CheckInCommand(
            UUID          employeeId,
            UUID          filialeId,
            LocalDateTime checkIn
    ) {}

    record CheckOutCommand(
            UUID          employeeId,
            UUID          filialeId,
            LocalDate     date,
            LocalDateTime checkOut
    ) {}

    record UpsertTimesheetCommand(
            UUID            employeeId,
            UUID            filialeId,
            LocalDate       date,
            LocalDateTime   checkIn,
            LocalDateTime   checkOut,
            TimesheetStatus status,
            UUID            leaveRequestId,
            String          notes,
            UUID            updatedBy
    ) {}

    record TimesheetFilter(
            TimesheetStatus status,
            LocalDate       dateFrom,
            LocalDate       dateTo,
            UUID            employeeId
    ) {}

    record SubmitOvertimeCommand(
            UUID        employeeId,
            UUID        filialeId,
            LocalDate   date,
            BigDecimal  plannedHours,
            String      reason,
            UUID        createdBy
    ) {}

    record ApproveOvertimeCommand(
            UUID   overtimeRequestId,
            UUID   filialeId,
            UUID   managerId,
            BigDecimal actualHours,
            String comment
    ) {}

    record RejectOvertimeCommand(
            UUID   overtimeRequestId,
            UUID   filialeId,
            UUID   managerId,
            String comment
    ) {}

    Timesheet checkIn(CheckInCommand command);

    Timesheet checkOut(CheckOutCommand command);

    Timesheet upsertTimesheet(UpsertTimesheetCommand command);

    Timesheet getByEmployeeAndDate(UUID employeeId, LocalDate date, UUID filialeId);

    PagedResult<Timesheet> listByEmployee(UUID employeeId, UUID filialeId,
                                          TimesheetFilter filter, int page, int size);

    PagedResult<Timesheet> listByFiliale(UUID filialeId,
                                         TimesheetFilter filter, int page, int size);

    OvertimeRequest submitOvertimeRequest(SubmitOvertimeCommand command);

    OvertimeRequest approveOvertime(ApproveOvertimeCommand command);

    OvertimeRequest rejectOvertime(RejectOvertimeCommand command);

    OvertimeRequest getOvertimeById(UUID overtimeRequestId, UUID filialeId);

    PagedResult<OvertimeRequest> listOvertimeByFiliale(UUID filialeId, OvertimeStatus status,
                                                       int page, int size);
}
