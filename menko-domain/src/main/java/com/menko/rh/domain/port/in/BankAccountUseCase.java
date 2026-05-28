package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.BankAccount;

import java.util.List;
import java.util.UUID;

public interface BankAccountUseCase {

    record CreateBankAccountCommand(
            UUID employeeId,
            UUID filialeId,
            String bankName,
            String accountHolderName,
            String accountNumber,
            String iban,
            String swiftCode,
            String bankBranch,
            boolean primary,
            UUID createdBy
    ) {}

    record UpdateBankAccountCommand(
            UUID id,
            UUID employeeId,
            UUID filialeId,
            String bankName,
            String accountHolderName,
            String accountNumber,
            String iban,
            String swiftCode,
            String bankBranch,
            UUID updatedBy
    ) {}

    BankAccount create(CreateBankAccountCommand command);

    BankAccount update(UpdateBankAccountCommand command);

    List<BankAccount> listByEmployee(UUID employeeId, UUID filialeId);

    void setPrimary(UUID id, UUID employeeId, UUID filialeId, UUID updatedBy);

    void deactivate(UUID id, UUID employeeId, UUID filialeId, UUID updatedBy);
}
