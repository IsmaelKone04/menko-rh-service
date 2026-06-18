package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.EmploymentStatus;
import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.QualificationLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "employees", indexes = {
        @Index(name = "idx_employees_filiale",        columnList = "filiale_id"),
        @Index(name = "idx_employees_department",     columnList = "department_id"),
        @Index(name = "idx_employees_position",       columnList = "position_id"),
        @Index(name = "idx_employees_manager",        columnList = "manager_id"),
        @Index(name = "idx_employees_user",           columnList = "user_id"),
        @Index(name = "idx_employees_status",         columnList = "filiale_id,employment_status"),
        @Index(name = "idx_employees_contract_type",  columnList = "filiale_id,contract_type"),
        @Index(name = "idx_employees_hire_date",      columnList = "hire_date"),
        @Index(name = "idx_employees_number",         columnList = "employee_number"),
        @Index(name = "idx_employees_name",           columnList = "filiale_id,last_name,first_name")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeJpaEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", unique = true)
    private UUID userId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "position_id")
    private UUID positionId;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "employee_number", nullable = false, length = 50)
    private String employeeNumber;

    // Informations personnelles
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", columnDefinition = "gender_type")
    private GenderType gender;

    @Column(length = 100)
    private String nationality;

    @Enumerated(EnumType.STRING)
    @Column(name = "qualification_level", length = 20)
    private QualificationLevel qualificationLevel;

    @Column(name = "national_id", length = 50)
    private String nationalId;

    @Column(name = "cnps_number", length = 50)
    private String cnpsNumber;

    // Contact
    @Column(name = "professional_email", length = 255)
    private String professionalEmail;

    @Column(name = "personal_email", length = 255)
    private String personalEmail;

    @Column(name = "phone_primary", length = 20)
    private String phonePrimary;

    @Column(name = "phone_secondary", length = 20)
    private String phoneSecondary;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String country;

    // Emploi
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, columnDefinition = "contract_type")
    private ContractType contractType;

    @Column(name = "contract_start_date")
    private LocalDate contractStartDate;

    @Column(name = "contract_end_date")
    private LocalDate contractEndDate;

    @Column(name = "probation_end_date")
    private LocalDate probationEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false, columnDefinition = "employment_status")
    @Builder.Default
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Column(name = "termination_reason", columnDefinition = "TEXT")
    private String terminationReason;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    // Audit
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;
}
