package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "shift_types",
       uniqueConstraints = @UniqueConstraint(columnNames = {"filiale_id", "name"}),
       indexes = @Index(name = "idx_shift_types_filiale", columnList = "filiale_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShiftTypeJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "break_duration_minutes", nullable = false)
    private int breakDurationMinutes;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "active", nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
