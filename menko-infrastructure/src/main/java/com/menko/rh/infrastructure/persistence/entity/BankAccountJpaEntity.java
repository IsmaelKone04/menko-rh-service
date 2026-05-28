package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.infrastructure.persistence.converter.EncryptedStringConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bank_accounts", indexes = {
        @Index(name = "idx_bank_accounts_employee", columnList = "employee_id"),
        @Index(name = "idx_bank_accounts_primary",  columnList = "employee_id,is_primary")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BankAccountJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @Column(name = "account_holder_name", nullable = false, length = 200)
    private String accountHolderName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "account_number_encrypted", nullable = false, columnDefinition = "TEXT")
    private String accountNumber;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "iban_encrypted", columnDefinition = "TEXT")
    private String iban;

    @Column(name = "swift_code", length = 20)
    private String swiftCode;

    @Column(name = "bank_branch", length = 100)
    private String bankBranch;

    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;
}
