package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "certifications", indexes = {
        @Index(name = "idx_certifications_emp",     columnList = "employee_id"),
        @Index(name = "idx_certifications_expiry",  columnList = "expiry_date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CertificationJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 150)
    private String issuer;

    @Column(name = "obtained_date", nullable = false)
    private LocalDate obtainedDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "session_id")
    private UUID sessionId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
