package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.HolidayJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HolidayJpaRepository extends JpaRepository<HolidayJpaEntity, UUID> {

    @Query("SELECT COUNT(h) > 0 FROM HolidayJpaEntity h " +
           "WHERE h.active = TRUE AND h.date = :date " +
           "AND (h.filialeId IS NULL OR h.filialeId = :filialeId)")
    boolean isHoliday(@Param("filialeId") UUID filialeId, @Param("date") LocalDate date);

    @Query("SELECT h FROM HolidayJpaEntity h " +
           "WHERE h.active = TRUE " +
           "AND h.date BETWEEN :from AND :to " +
           "AND (h.filialeId IS NULL OR h.filialeId = :filialeId)")
    List<HolidayJpaEntity> findActiveByDateRange(
            @Param("filialeId") UUID filialeId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT h FROM HolidayJpaEntity h " +
           "WHERE h.date BETWEEN :from AND :to " +
           "AND (h.filialeId IS NULL OR h.filialeId = :filialeId)")
    List<HolidayJpaEntity> findByDateRange(
            @Param("filialeId") UUID filialeId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT h FROM HolidayJpaEntity h " +
           "WHERE YEAR(h.date) = :year " +
           "AND (h.filialeId IS NULL OR h.filialeId = :filialeId)")
    List<HolidayJpaEntity> findByYear(
            @Param("filialeId") UUID filialeId,
            @Param("year") int year);
}
