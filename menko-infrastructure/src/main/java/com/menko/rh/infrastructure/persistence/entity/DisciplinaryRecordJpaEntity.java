package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "disciplinary_records", indexes = {
        @Index(name = "idx_disciplinary_employee", columnList = "employee_id"),
        @Index(name = "idx_disciplinary_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_disciplinary_status",   columnList = "status")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DisciplinaryRecordJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "type_id", nullable = false)
    private UUID typeId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(name = "notification_date")
    private LocalDate notificationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisciplinaryRecordStatus status;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "rh_validated_by")
    private UUID rhValidatedBy;

    @Column(name = "direction_validated_by")
    private UUID directionValidatedBy;

    @Column(name = "rh_validated_at")
    private LocalDateTime rhValidatedAt;

    @Column(name = "direction_validated_at")
    private LocalDateTime directionValidatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
