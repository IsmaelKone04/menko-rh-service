package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "leave_types")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LeaveTypeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false)
    private boolean paid;

    @Column(name = "requires_medical_certificate", nullable = false)
    private boolean requiresMedicalCertificate;

    @Column(name = "max_days_per_year")
    private Integer maxDaysPerYear;

    @Column(name = "default_days", nullable = false)
    private int defaultDays;

    @Column(nullable = false)
    private boolean active;
}
