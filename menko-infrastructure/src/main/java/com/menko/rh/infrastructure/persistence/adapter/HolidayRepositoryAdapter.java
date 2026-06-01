package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Holiday;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.HolidayJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.HolidayJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class HolidayRepositoryAdapter implements HolidayRepositoryPort {

    private final HolidayJpaRepository holidayJpaRepository;

    @Override
    public Holiday save(Holiday holiday) {
        return toDomain(holidayJpaRepository.save(toEntity(holiday)));
    }

    @Override
    public Optional<Holiday> findById(UUID id) {
        return holidayJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean isHoliday(UUID filialeId, LocalDate date) {
        return holidayJpaRepository.isHoliday(filialeId, date);
    }

    @Override
    public int countWorkingDays(UUID filialeId, LocalDate from, LocalDate to) {
        List<HolidayJpaEntity> holidays = holidayJpaRepository.findActiveByDateRange(filialeId, from, to);
        Set<LocalDate> holidayDates = holidays.stream()
                .map(HolidayJpaEntity::getDate)
                .collect(Collectors.toSet());

        int count = 0;
        LocalDate current = from;
        while (!current.isAfter(to)) {
            DayOfWeek dow = current.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !holidayDates.contains(current)) {
                count++;
            }
            current = current.plusDays(1);
        }
        return count;
    }

    @Override
    public List<Holiday> findByDateRange(UUID filialeId, LocalDate from, LocalDate to) {
        return holidayJpaRepository.findByDateRange(filialeId, from, to)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Holiday> findByYear(UUID filialeId, int year) {
        return holidayJpaRepository.findByYear(filialeId, year)
                .stream().map(this::toDomain).toList();
    }

    // ---- Mappers ----

    private Holiday toDomain(HolidayJpaEntity e) {
        return Holiday.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .date(e.getDate())
                .label(e.getLabel())
                .recurring(e.isRecurring())
                .active(e.isActive())
                .build();
    }

    private HolidayJpaEntity toEntity(Holiday h) {
        return HolidayJpaEntity.builder()
                .id(h.getId())
                .filialeId(h.getFilialeId())
                .date(h.getDate())
                .label(h.getLabel())
                .recurring(h.isRecurring())
                .active(h.isActive())
                .build();
    }
}
