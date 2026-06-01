package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_templates",
       uniqueConstraints = @UniqueConstraint(columnNames = {"filiale_id", "event_type"}),
       indexes = @Index(name = "idx_notif_templates_filiale", columnList = "filiale_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationTemplateJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "title_template", nullable = false, columnDefinition = "TEXT")
    private String titleTemplate;

    @Column(name = "body_template", nullable = false, columnDefinition = "TEXT")
    private String bodyTemplate;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
