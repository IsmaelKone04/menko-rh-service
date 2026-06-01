package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.AccidentSeverity;
import com.menko.rh.domain.model.WorkAccidentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "work_accidents", indexes = {
        @Index(name = "idx_work_accidents_employee", columnList = "employee_id"),
        @Index(name = "idx_work_accidents_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_work_accidents_status",   columnList = "status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkAccidentJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "accident_date", nullable = false)
    private LocalDate accidentDate;

    @Column(name = "declaration_date")
    private LocalDate declarationDate;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 50)
    private AccidentSeverity severity;

    @Column(name = "work_stoppage_days", nullable = false)
    private int workStoppageDays;

    @Column(name = "witness_names", columnDefinition = "TEXT")
    private String witnessNames;

    @Column(name = "location")
    private String location;

    @Column(name = "cnps_declared", nullable = false)
    private boolean cnpsDeclared;

    @Column(name = "cnps_declaration_date")
    private LocalDate cnpsDeclarationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private WorkAccidentStatus status;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
