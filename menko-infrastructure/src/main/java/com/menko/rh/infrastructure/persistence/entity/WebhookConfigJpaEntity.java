package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_configs",
       indexes = @Index(name = "idx_webhook_configs_filiale", columnList = "filiale_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WebhookConfigJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "secret", length = 255)
    private String secret;

    @Column(name = "events", nullable = false, columnDefinition = "TEXT")
    private String events;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
