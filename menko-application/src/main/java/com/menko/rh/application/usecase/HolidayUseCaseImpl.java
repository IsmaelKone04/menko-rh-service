package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.HolidayNotFoundException;
import com.menko.rh.domain.model.Holiday;
import com.menko.rh.domain.port.in.HolidayUseCase;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HolidayUseCaseImpl implements HolidayUseCase {

    private final HolidayRepositoryPort holidayRepositoryPort;

    @Override
    @Transactional
    public Holiday create(CreateHolidayCommand command) {
        return holidayRepositoryPort.save(Holiday.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .date(command.date())
                .label(command.label())
                .recurring(command.recurring())
                .active(true)
                .build());
    }

    @Override
    @Transactional
    public Holiday update(UpdateHolidayCommand command) {
        Holiday existing = holidayRepositoryPort.findById(command.id())
                .orElseThrow(() -> new HolidayNotFoundException(command.id()));
        return holidayRepositoryPort.save(existing.toBuilder()
                .label(command.label())
                .recurring(command.recurring())
                .active(command.active())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Holiday getById(UUID id) {
        return holidayRepositoryPort.findById(id)
                .orElseThrow(() -> new HolidayNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Holiday> listByYear(UUID filialeId, int year) {
        return holidayRepositoryPort.findByYear(filialeId, year);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Holiday> listByRange(UUID filialeId, LocalDate from, LocalDate to) {
        return holidayRepositoryPort.findByDateRange(filialeId, from, to);
    }
}
