package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "shift_assignments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"schedule_id", "employee_id", "day_date"}),
       indexes = {
               @Index(name = "idx_shift_assignments_schedule", columnList = "schedule_id"),
               @Index(name = "idx_shift_assignments_employee", columnList = "employee_id"),
               @Index(name = "idx_shift_assignments_day",      columnList = "day_date")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftAssignmentJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "schedule_id", nullable = false)
    private UUID scheduleId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "shift_type_id", nullable = false)
    private UUID shiftTypeId;

    @Column(name = "day_date", nullable = false)
    private LocalDate dayDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
