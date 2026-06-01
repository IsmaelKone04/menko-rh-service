package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.PayrollElementNotFoundException;
import com.menko.rh.domain.model.PayrollElement;
import com.menko.rh.domain.model.PayrollElementType;
import com.menko.rh.domain.port.in.PayrollElementUseCase;
import com.menko.rh.domain.port.out.PayrollElementRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollElementUseCaseImpl implements PayrollElementUseCase {

    private final PayrollElementRepositoryPort payrollElementRepository;

    @Override
    public PayrollElement create(CreatePayrollElementCommand command) {
        PayrollElement element = new PayrollElement(
                UUID.randomUUID(),
                command.employeeId(),
                command.filialeId(),
                command.year(),
                command.month(),
                command.elementType(),
                command.label(),
                command.amount(),
                command.description(),
                command.createdBy(),
                null,
                null
        );
        return payrollElementRepository.save(element);
    }

    @Override
    public PayrollElement update(UUID id, UUID filialeId, UpdatePayrollElementCommand command) {
        PayrollElement existing = findOrThrow(id, filialeId);
        PayrollElement updated = new PayrollElement(
                existing.id(),
                existing.employeeId(),
                existing.filialeId(),
                existing.year(),
                existing.month(),
                command.elementType() != null ? command.elementType() : existing.elementType(),
                command.label()       != null ? command.label()       : existing.label(),
                command.amount()      != null ? command.amount()      : existing.amount(),
                command.description() != null ? command.description() : existing.description(),
                existing.createdBy(),
                existing.createdAt(),
                null
        );
        return payrollElementRepository.save(updated);
    }

    @Override
    public void delete(UUID id, UUID filialeId) {
        findOrThrow(id, filialeId);
        payrollElementRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollElement getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<PayrollElement> listByFilialeAndPeriod(UUID filialeId, int year, int month, int page, int size) {
        List<PayrollElement> content = payrollElementRepository.findByFilialeAndPeriodPaged(filialeId, year, month, page, size);
        long total = payrollElementRepository.countByFilialeAndPeriod(filialeId, year, month);
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return new PagedResult<>(content, total, totalPages, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollElement> getByEmployee(UUID employeeId, UUID filialeId, int year, int month) {
        return payrollElementRepository.findByEmployeeAndPeriod(employeeId, year, month)
                .stream().filter(e -> filialeId.equals(e.filialeId())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollMonthlySummary getMonthlySummary(UUID filialeId, int year, int month) {
        List<PayrollElement> elements = payrollElementRepository.findByFilialeAndPeriod(filialeId, year, month);

        BigDecimal totalBonuses     = sum(elements, PayrollElementType.BONUS);
        BigDecimal totalDeductions  = sum(elements, PayrollElementType.DEDUCTION);
        BigDecimal totalAdvances    = sum(elements, PayrollElementType.ADVANCE);
        BigDecimal totalAllowances  = sum(elements, PayrollElementType.ALLOWANCE);
        BigDecimal totalOther       = sum(elements, PayrollElementType.OTHER);
        long employeeCount = elements.stream().map(PayrollElement::employeeId).distinct().count();

        return new PayrollMonthlySummary(
                filialeId, year, month,
                totalBonuses, totalDeductions, totalAdvances, totalAllowances, totalOther,
                elements.size(), employeeCount
        );
    }

    private BigDecimal sum(List<PayrollElement> elements, PayrollElementType type) {
        return elements.stream()
                .filter(e -> e.elementType() == type)
                .map(PayrollElement::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PayrollElement findOrThrow(UUID id, UUID filialeId) {
        return payrollElementRepository.findById(id)
                .filter(e -> filialeId.equals(e.filialeId()))
                .orElseThrow(() -> new PayrollElementNotFoundException(id.toString()));
    }
}
