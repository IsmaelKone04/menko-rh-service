package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "position_required_skills")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PositionRequiredSkillJpaEntity {

    @EmbeddedId
    private PositionSkillId id;

    @Column(name = "required_level", nullable = false)
    private int requiredLevel;

    @Embeddable
    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @EqualsAndHashCode
    public static class PositionSkillId implements Serializable {

        @Column(name = "position_id", nullable = false)
        private UUID positionId;

        @Column(name = "skill_id", nullable = false)
        private UUID skillId;
    }
}
