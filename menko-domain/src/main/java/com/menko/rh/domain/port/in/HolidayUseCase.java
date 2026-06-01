package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Holiday;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HolidayUseCase {

    record CreateHolidayCommand(
            UUID      filialeId,
            LocalDate date,
            String    label,
            boolean   recurring
    ) {}

    record UpdateHolidayCommand(
            UUID    id,
            String  label,
            boolean recurring,
            boolean active
    ) {}

    Holiday create(CreateHolidayCommand command);

    Holiday update(UpdateHolidayCommand command);

    Holiday getById(UUID id);

    List<Holiday> listByYear(UUID filialeId, int year);

    List<Holiday> listByRange(UUID filialeId, LocalDate from, LocalDate to);
}
