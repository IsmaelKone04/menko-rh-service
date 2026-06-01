package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.PayrollElement;
import com.menko.rh.domain.model.PayrollElementType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PayrollElementUseCase {

    PayrollElement create(CreatePayrollElementCommand command);

    PayrollElement update(UUID id, UUID filialeId, UpdatePayrollElementCommand command);

    void delete(UUID id, UUID filialeId);

    PayrollElement getById(UUID id, UUID filialeId);

    PagedResult<PayrollElement> listByFilialeAndPeriod(UUID filialeId, int year, int month, int page, int size);

    List<PayrollElement> getByEmployee(UUID employeeId, UUID filialeId, int year, int month);

    PayrollMonthlySummary getMonthlySummary(UUID filialeId, int year, int month);

    record CreatePayrollElementCommand(
            UUID              employeeId,
            UUID              filialeId,
            int               year,
            int               month,
            PayrollElementType elementType,
            String            label,
            BigDecimal        amount,
            String            description,
            UUID              createdBy
    ) {}

    record UpdatePayrollElementCommand(
            PayrollElementType elementType,
            String             label,
            BigDecimal         amount,
            String             description
    ) {}

    record PayrollMonthlySummary(
            UUID       filialeId,
            int        year,
            int        month,
            BigDecimal totalBonuses,
            BigDecimal totalDeductions,
            BigDecimal totalAdvances,
            BigDecimal totalAllowances,
            BigDecimal totalOther,
            long       elementCount,
            long       employeeCount
    ) {}
}
