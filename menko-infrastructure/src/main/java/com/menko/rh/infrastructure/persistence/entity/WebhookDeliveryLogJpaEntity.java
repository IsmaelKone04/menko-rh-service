package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_delivery_logs",
       indexes = @Index(name = "idx_webhook_logs_config", columnList = "webhook_config_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WebhookDeliveryLogJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "webhook_config_id", nullable = false)
    private UUID webhookConfigId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
