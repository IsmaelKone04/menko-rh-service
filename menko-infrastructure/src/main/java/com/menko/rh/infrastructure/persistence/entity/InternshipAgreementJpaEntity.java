package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.InternshipStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "internship_agreements", indexes = {
        @Index(name = "idx_internships_filiale", columnList = "filiale_id"),
        @Index(name = "idx_internships_status",  columnList = "status"),
        @Index(name = "idx_internships_tutor",   columnList = "company_tutor_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InternshipAgreementJpaEntity {

    @Id
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "student_first_name", nullable = false, length = 100)
    private String studentFirstName;

    @Column(name = "student_last_name", nullable = false, length = 100)
    private String studentLastName;

    @Column(name = "student_email", length = 255)
    private String studentEmail;

    @Column(name = "student_phone", length = 30)
    private String studentPhone;

    @Column(nullable = false, length = 200)
    private String school;

    @Column(name = "school_tutor", length = 200)
    private String schoolTutor;

    @Column(name = "company_tutor_id")
    private UUID companyTutorId;

    @Column(nullable = false, length = 500)
    private String subject;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InternshipStatus status;

    @Column(name = "converted_employee_id")
    private UUID convertedEmployeeId;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    // Champs CDC (conformité réglementaire)
    @Column(name = "residence_address", columnDefinition = "TEXT")
    private String residenceAddress;

    @Column(length = 100)
    private String nationality;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 20)
    private GenderType gender;

    @Column(length = 255)
    private String qualification;

    @Column(name = "contract_reference", length = 100)
    private String contractReference;

    @Column(name = "stipend", precision = 15, scale = 2)
    private BigDecimal stipend;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
