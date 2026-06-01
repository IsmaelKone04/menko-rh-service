package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.EvaluationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "evaluation_templates", indexes = {
        @Index(name = "idx_eval_templates_filiale", columnList = "filiale_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EvaluationTemplateJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EvaluationType type;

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
