package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class BankAccountResponse {
    private final UUID id;
    private final UUID employeeId;
    private final String bankName;
    private final String accountHolderName;
    private final String accountNumber;
    private final String iban;
    private final String swiftCode;
    private final String bankBranch;
    private final boolean primary;
    private final boolean active;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
