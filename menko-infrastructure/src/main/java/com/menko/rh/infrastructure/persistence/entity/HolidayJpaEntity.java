package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "holidays", indexes = {
        @Index(name = "idx_holidays_date", columnList = "date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HolidayJpaEntity {

    @Id
    private UUID id;

    @Column(name = "filiale_id")
    private UUID filialeId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false)
    private boolean recurring;

    @Column(nullable = false)
    private boolean active;
}
