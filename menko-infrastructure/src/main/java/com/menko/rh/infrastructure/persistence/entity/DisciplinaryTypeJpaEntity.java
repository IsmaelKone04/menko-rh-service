package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "disciplinary_types")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DisciplinaryTypeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, unique = true)
    private DisciplinarySanctionCode code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "legal_delay_days", nullable = false)
    private int legalDelayDays;

    @Column(nullable = false)
    private boolean active;
}
