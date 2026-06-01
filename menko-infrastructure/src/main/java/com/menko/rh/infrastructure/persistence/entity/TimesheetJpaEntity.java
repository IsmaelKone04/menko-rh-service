package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.TimesheetStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "timesheets", indexes = {
        @Index(name = "idx_timesheets_employee", columnList = "employee_id"),
        @Index(name = "idx_timesheets_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_timesheets_date",     columnList = "date"),
        @Index(name = "idx_timesheets_status",   columnList = "status")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TimesheetJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "check_in")
    private LocalDateTime checkIn;

    @Column(name = "check_out")
    private LocalDateTime checkOut;

    @Column(name = "planned_check_in")
    private LocalTime plannedCheckIn;

    @Column(name = "planned_check_out")
    private LocalTime plannedCheckOut;

    @Column(name = "break_duration_minutes", nullable = false)
    private int breakDurationMinutes;

    @Column(name = "worked_minutes")
    private Integer workedMinutes;

    @Column(name = "late_minutes", nullable = false)
    private int lateMinutes;

    @Column(name = "overtime_minutes", nullable = false)
    private int overtimeMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "timesheet_status")
    private TimesheetStatus status;

    @Column(name = "leave_request_id")
    private UUID leaveRequestId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
