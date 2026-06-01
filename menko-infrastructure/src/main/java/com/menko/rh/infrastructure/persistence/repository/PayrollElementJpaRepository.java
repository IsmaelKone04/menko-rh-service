package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.PayrollElementJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PayrollElementJpaRepository extends JpaRepository<PayrollElementJpaEntity, UUID> {

    List<PayrollElementJpaEntity> findByFilialeIdAndYearAndMonth(UUID filialeId, int year, int month);

    Page<PayrollElementJpaEntity> findByFilialeIdAndYearAndMonth(UUID filialeId, int year, int month, Pageable pageable);

    long countByFilialeIdAndYearAndMonth(UUID filialeId, int year, int month);

    List<PayrollElementJpaEntity> findByEmployeeIdAndYearAndMonth(UUID employeeId, int year, int month);
}
