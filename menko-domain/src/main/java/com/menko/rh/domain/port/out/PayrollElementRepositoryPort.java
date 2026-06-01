package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.PayrollElement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayrollElementRepositoryPort {

    PayrollElement save(PayrollElement element);

    Optional<PayrollElement> findById(UUID id);

    List<PayrollElement> findByFilialeAndPeriod(UUID filialeId, int year, int month);

    List<PayrollElement> findByFilialeAndPeriodPaged(UUID filialeId, int year, int month, int page, int size);

    long countByFilialeAndPeriod(UUID filialeId, int year, int month);

    List<PayrollElement> findByEmployeeAndPeriod(UUID employeeId, int year, int month);

    void deleteById(UUID id);
}
