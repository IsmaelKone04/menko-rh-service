package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.ShiftType;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface ShiftTypeUseCase {

    ShiftType createShiftType(CreateShiftTypeCommand command);

    ShiftType updateShiftType(UUID id, UUID filialeId, UpdateShiftTypeCommand command);

    ShiftType getById(UUID id, UUID filialeId);

    List<ShiftType> listByFiliale(UUID filialeId, boolean activeOnly);

    ShiftType toggleActive(UUID id, UUID filialeId);

    record CreateShiftTypeCommand(
            UUID      filialeId,
            String    name,
            LocalTime startTime,
            LocalTime endTime,
            int       breakDurationMinutes,
            String    color
    ) {}

    record UpdateShiftTypeCommand(
            String    name,
            LocalTime startTime,
            LocalTime endTime,
            int       breakDurationMinutes,
            String    color
    ) {}
}
