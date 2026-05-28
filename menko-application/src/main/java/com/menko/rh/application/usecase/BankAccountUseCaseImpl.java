package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.BankAccountNotFoundException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.BankAccount;
import com.menko.rh.domain.port.in.BankAccountUseCase;
import com.menko.rh.domain.port.out.BankAccountRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankAccountUseCaseImpl implements BankAccountUseCase {

    private final BankAccountRepositoryPort bankAccountRepository;
    private final EmployeeRepositoryPort employeeRepository;

    @Override
    @Transactional
    public BankAccount create(CreateBankAccountCommand command) {
        // Verify employee belongs to the filiale
        employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        if (command.primary()) {
            bankAccountRepository.clearPrimaryForEmployee(command.employeeId());
        }

        BankAccount account = BankAccount.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .bankName(command.bankName())
                .accountHolderName(command.accountHolderName())
                .accountNumber(command.accountNumber())
                .iban(command.iban())
                .swiftCode(command.swiftCode())
                .bankBranch(command.bankBranch())
                .primary(command.primary())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(command.createdBy())
                .updatedBy(command.createdBy())
                .build();

        log.info("Creating bank account for employee={}", command.employeeId());
        return bankAccountRepository.save(account);
    }

    @Override
    @Transactional
    public BankAccount update(UpdateBankAccountCommand command) {
        employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        BankAccount existing = bankAccountRepository.findByIdAndEmployeeId(command.id(), command.employeeId())
                .orElseThrow(() -> new BankAccountNotFoundException(command.id().toString()));

        BankAccount updated = existing.toBuilder()
                .bankName(command.bankName())
                .accountHolderName(command.accountHolderName())
                .accountNumber(command.accountNumber())
                .iban(command.iban())
                .swiftCode(command.swiftCode())
                .bankBranch(command.bankBranch())
                .updatedAt(LocalDateTime.now())
                .updatedBy(command.updatedBy())
                .build();

        return bankAccountRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccount> listByEmployee(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        return bankAccountRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional
    public void setPrimary(UUID id, UUID employeeId, UUID filialeId, UUID updatedBy) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        BankAccount account = bankAccountRepository.findByIdAndEmployeeId(id, employeeId)
                .orElseThrow(() -> new BankAccountNotFoundException(id.toString()));

        bankAccountRepository.clearPrimaryForEmployee(employeeId);
        account.markAsPrimary(updatedBy);
        bankAccountRepository.save(account);
    }

    @Override
    @Transactional
    public void deactivate(UUID id, UUID employeeId, UUID filialeId, UUID updatedBy) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        BankAccount account = bankAccountRepository.findByIdAndEmployeeId(id, employeeId)
                .orElseThrow(() -> new BankAccountNotFoundException(id.toString()));

        account.deactivate(updatedBy);
        bankAccountRepository.save(account);
    }
}
