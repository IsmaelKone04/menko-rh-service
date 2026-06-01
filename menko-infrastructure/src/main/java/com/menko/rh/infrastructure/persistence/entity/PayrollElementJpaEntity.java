package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.PayrollElementType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payroll_elements", indexes = {
        @Index(name = "idx_pe_filiale_period",  columnList = "filiale_id, year, month"),
        @Index(name = "idx_pe_employee_period", columnList = "employee_id, year, month"),
        @Index(name = "idx_pe_type",            columnList = "element_type")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollElementJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "year", nullable = false)
    private int year;

    @Column(name = "month", nullable = false)
    private int month;

    @Enumerated(EnumType.STRING)
    @Column(name = "element_type", nullable = false, length = 50)
    private PayrollElementType elementType;

    @Column(name = "label", nullable = false, length = 200)
    private String label;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
