package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.OvertimeStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "overtime_requests", indexes = {
        @Index(name = "idx_overtime_employee", columnList = "employee_id"),
        @Index(name = "idx_overtime_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_overtime_status",   columnList = "status"),
        @Index(name = "idx_overtime_date",     columnList = "date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class OvertimeRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "planned_hours", nullable = false, precision = 4, scale = 1)
    private BigDecimal plannedHours;

    @Column(name = "actual_hours", precision = 4, scale = 1)
    private BigDecimal actualHours;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "overtime_status")
    private OvertimeStatus status;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "manager_comment", columnDefinition = "TEXT")
    private String managerComment;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
