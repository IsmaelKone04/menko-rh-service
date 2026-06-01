package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.TrainingType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "training_catalog", indexes = {
        @Index(name = "idx_training_catalog_filiale", columnList = "filiale_id"),
        @Index(name = "idx_training_catalog_type",    columnList = "type")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TrainingCatalogJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrainingType type;

    @Column(name = "duration_hours", nullable = false)
    private int durationHours;

    @Column(precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(length = 150)
    private String provider;

    @Column(name = "filiale_id")
    private UUID filialeId;

    @Column(nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
