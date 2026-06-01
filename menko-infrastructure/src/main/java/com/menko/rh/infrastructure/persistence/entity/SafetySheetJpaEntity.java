package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "safety_sheets", indexes = {
        @Index(name = "idx_safety_sheets_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_safety_sheets_position", columnList = "position_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SafetySheetJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "position_id", nullable = false)
    private UUID positionId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "risks", columnDefinition = "TEXT")
    private String risks;

    @Column(name = "protective_equipment", columnDefinition = "TEXT")
    private String protectiveEquipment;

    @Column(name = "emergency_procedures", columnDefinition = "TEXT")
    private String emergencyProcedures;

    @Column(name = "specific_instructions", columnDefinition = "TEXT")
    private String specificInstructions;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
