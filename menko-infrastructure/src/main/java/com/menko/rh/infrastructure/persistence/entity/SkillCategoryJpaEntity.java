package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.SkillType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "skill_categories", indexes = {
        @Index(name = "idx_skill_categories_type", columnList = "type")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SkillCategoryJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "skill_type")
    private SkillType type;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
