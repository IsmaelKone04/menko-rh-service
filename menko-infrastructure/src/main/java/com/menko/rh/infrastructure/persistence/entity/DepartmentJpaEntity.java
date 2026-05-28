package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "departments", indexes = {
        @Index(name = "idx_departments_filiale", columnList = "filiale_id"),
        @Index(name = "idx_departments_parent",  columnList = "parent_id"),
        @Index(name = "idx_departments_manager", columnList = "manager_user_id"),
        @Index(name = "idx_departments_active",  columnList = "filiale_id,active")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DepartmentJpaEntity {

    @Id
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "manager_user_id")
    private UUID managerUserId;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;
}
