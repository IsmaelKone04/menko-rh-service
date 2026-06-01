package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.ObjectiveStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "objectives", indexes = {
        @Index(name = "idx_objectives_employee", columnList = "employee_id"),
        @Index(name = "idx_objectives_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_objectives_status",   columnList = "status")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ObjectiveJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ObjectiveStatus status;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "manager_validated_at")
    private LocalDateTime managerValidatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
