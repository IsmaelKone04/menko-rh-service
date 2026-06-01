package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.LeaveBalance;
import com.menko.rh.domain.model.LeaveRequest;
import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LeaveUseCase {

    record SubmitLeaveRequestCommand(
            UUID       employeeId,
            UUID       filialeId,
            UUID       leaveTypeId,
            LocalDate  startDate,
            LocalDate  endDate,
            boolean    halfDay,
            String     halfDayPeriod,
            String     reason,
            String     attachmentPath,
            UUID       createdBy
    ) {}

    record ApproveLeaveRequestCommand(
            UUID   requestId,
            UUID   filialeId,
            UUID   approverId,
            String comment
    ) {}

    record RejectLeaveRequestCommand(
            UUID   requestId,
            UUID   filialeId,
            UUID   rejecterId,
            String comment
    ) {}

    record LeaveRequestFilter(
            UUID               employeeId,
            UUID               leaveTypeId,
            LeaveRequestStatus status,
            LocalDate          dateFrom,
            LocalDate          dateTo
    ) {}

    LeaveRequest submitRequest(SubmitLeaveRequestCommand command);

    void cancelRequest(UUID requestId, UUID employeeId, UUID filialeId);

    LeaveRequest managerApprove(ApproveLeaveRequestCommand command);

    LeaveRequest managerReject(RejectLeaveRequestCommand command);

    LeaveRequest rhApprove(ApproveLeaveRequestCommand command);

    LeaveRequest rhReject(RejectLeaveRequestCommand command);

    LeaveRequest getById(UUID requestId, UUID filialeId);

    PagedResult<LeaveRequest> listByEmployee(UUID employeeId, UUID filialeId,
                                             LeaveRequestFilter filter, int page, int size);

    PagedResult<LeaveRequest> listByFiliale(UUID filialeId,
                                            LeaveRequestFilter filter, int page, int size);

    PagedResult<LeaveRequest> listPendingForManager(UUID managerId, UUID filialeId,
                                                    int page, int size);

    LeaveBalance getBalance(UUID employeeId, UUID leaveTypeId, int year, UUID filialeId);

    List<LeaveBalance> listBalances(UUID employeeId, int year, UUID filialeId);

    LeaveBalance creditBalance(UUID employeeId, UUID leaveTypeId, int year,
                               BigDecimal days, UUID filialeId);
}
