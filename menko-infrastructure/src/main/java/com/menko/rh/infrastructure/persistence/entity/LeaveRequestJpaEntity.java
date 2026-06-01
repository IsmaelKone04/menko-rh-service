package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.LeaveRequestStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leave_requests", indexes = {
        @Index(name = "idx_leave_requests_employee", columnList = "employee_id"),
        @Index(name = "idx_leave_requests_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_leave_requests_status",   columnList = "status"),
        @Index(name = "idx_leave_requests_dates",    columnList = "start_date,end_date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LeaveRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "days_count", nullable = false, precision = 5, scale = 1)
    private BigDecimal daysCount;

    @Column(name = "half_day", nullable = false)
    private boolean halfDay;

    @Column(name = "half_day_period", length = 2)
    private String halfDayPeriod;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "leave_request_status")
    private LeaveRequestStatus status;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "manager_comment", columnDefinition = "TEXT")
    private String managerComment;

    @Column(name = "manager_validated_at")
    private LocalDateTime managerValidatedAt;

    @Column(name = "rh_id")
    private UUID rhId;

    @Column(name = "rh_comment", columnDefinition = "TEXT")
    private String rhComment;

    @Column(name = "rh_validated_at")
    private LocalDateTime rhValidatedAt;

    @Column(name = "attachment_path", columnDefinition = "TEXT")
    private String attachmentPath;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
