package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.ScheduleStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "weekly_schedules",
       uniqueConstraints = @UniqueConstraint(columnNames = {"filiale_id", "department_id", "week_start"}),
       indexes = {
               @Index(name = "idx_weekly_schedules_filiale",    columnList = "filiale_id"),
               @Index(name = "idx_weekly_schedules_dept_week",  columnList = "department_id, week_start"),
               @Index(name = "idx_weekly_schedules_status",     columnList = "status")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WeeklyScheduleJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ScheduleStatus status;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "published_at")
    private Instant publishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
