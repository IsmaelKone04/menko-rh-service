package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "document_categories")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DocumentCategoryJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "requires_sensitive_role", nullable = false)
    @Builder.Default
    private boolean requiresSensitiveRole = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
