package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class BankAccount {

    private final UUID id;
    private final UUID employeeId;
    private final String bankName;
    private final String accountHolderName;
    // Stored in cleartext in domain; encryption applied at infrastructure layer
    private final String accountNumber;
    private final String iban;
    private final String swiftCode;
    private final String bankBranch;
    private boolean primary;
    private boolean active;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private final UUID createdBy;
    private UUID updatedBy;

    public void deactivate(UUID updatedByUserId) {
        this.active = false;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsPrimary(UUID updatedByUserId) {
        this.primary = true;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }

    public void unmarkAsPrimary(UUID updatedByUserId) {
        this.primary = false;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }
}
