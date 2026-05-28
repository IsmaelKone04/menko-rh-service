package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "filiale_configs")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FilialeConfigJpaEntity {

    @Id
    private UUID id;

    @Column(name = "filiale_id", unique = true, nullable = false)
    private UUID filialeId;

    @Column(name = "matricule_prefix", length = 10)
    private String matriculePrefix;

    @Column(name = "matricule_format", length = 50)
    @Builder.Default
    private String matriculeFormat = "{PREFIX}-{YEAR}-{SEQ:4}";

    @Column(name = "max_leave_days", nullable = false)
    @Builder.Default
    private int maxLeaveDays = 30;

    @Column(name = "lock_after_attempts", nullable = false)
    @Builder.Default
    private int lockAfterAttempts = 5;

    @Column(name = "auto_unlock_minutes", nullable = false)
    @Builder.Default
    private int autoUnlockMinutes = 30;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String timezone = "Africa/Abidjan";

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "XOF";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
