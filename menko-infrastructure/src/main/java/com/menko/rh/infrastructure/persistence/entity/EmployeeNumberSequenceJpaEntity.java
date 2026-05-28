package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "employee_number_sequences")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeNumberSequenceJpaEntity {

    @Id
    @Column(name = "filiale_id")
    private UUID filialeId;

    @Column(name = "current_value", nullable = false)
    private int currentValue;
}
