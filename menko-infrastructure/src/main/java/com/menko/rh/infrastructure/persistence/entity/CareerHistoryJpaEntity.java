package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.EmploymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "career_history", indexes = {
        @Index(name = "idx_career_history_employee",       columnList = "employee_id"),
        @Index(name = "idx_career_history_effective_date", columnList = "effective_date"),
        @Index(name = "idx_career_history_change_type",    columnList = "change_type")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CareerHistoryJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, columnDefinition = "career_change_type")
    private CareerChangeType changeType;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    // Depuis
    @Column(name = "filiale_from_id")
    private UUID filialeFromId;

    @Column(name = "department_from_id")
    private UUID departmentFromId;

    @Column(name = "position_from_id")
    private UUID positionFromId;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type_from", columnDefinition = "contract_type")
    private ContractType contractTypeFrom;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status_from", columnDefinition = "employment_status")
    private EmploymentStatus employmentStatusFrom;

    @Column(name = "salary_from", precision = 15, scale = 2)
    private BigDecimal salaryFrom;

    // Vers
    @Column(name = "filiale_to_id")
    private UUID filialeToId;

    @Column(name = "department_to_id")
    private UUID departmentToId;

    @Column(name = "position_to_id")
    private UUID positionToId;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type_to", columnDefinition = "contract_type")
    private ContractType contractTypeTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status_to", columnDefinition = "employment_status")
    private EmploymentStatus employmentStatusTo;

    @Column(name = "salary_to", precision = 15, scale = 2)
    private BigDecimal salaryTo;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;
}
