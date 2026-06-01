package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Holiday;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HolidayRepositoryPort {

    Holiday save(Holiday holiday);

    Optional<Holiday> findById(UUID id);

    boolean isHoliday(UUID filialeId, LocalDate date);

    int countWorkingDays(UUID filialeId, LocalDate from, LocalDate to);

    List<Holiday> findByDateRange(UUID filialeId, LocalDate from, LocalDate to);

    List<Holiday> findByYear(UUID filialeId, int year);
}
