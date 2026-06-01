package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "medical_visits", indexes = {
        @Index(name = "idx_medical_visits_employee",  columnList = "employee_id"),
        @Index(name = "idx_medical_visits_filiale",   columnList = "filiale_id"),
        @Index(name = "idx_medical_visits_next_date", columnList = "next_visit_date")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalVisitJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_type", nullable = false, length = 50)
    private MedicalVisitType visitType;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 50)
    private MedicalVisitResult result;

    @Column(name = "doctor_name")
    private String doctorName;

    @Column(name = "next_visit_date")
    private LocalDate nextVisitDate;

    @Column(name = "restrictions", columnDefinition = "TEXT")
    private String restrictions;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
