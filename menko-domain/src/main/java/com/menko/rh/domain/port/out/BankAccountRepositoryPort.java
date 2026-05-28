package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.BankAccount;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountRepositoryPort {

    BankAccount save(BankAccount bankAccount);

    Optional<BankAccount> findById(UUID id);

    Optional<BankAccount> findByIdAndEmployeeId(UUID id, UUID employeeId);

    List<BankAccount> findByEmployeeId(UUID employeeId);

    List<BankAccount> findByEmployeeIdAndActive(UUID employeeId, boolean active);

    Optional<BankAccount> findPrimaryByEmployeeId(UUID employeeId);

    void clearPrimaryForEmployee(UUID employeeId);

    void delete(UUID id);
}
