package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.ShiftTypeNotFoundException;
import com.menko.rh.domain.model.ShiftType;
import com.menko.rh.domain.port.in.ShiftTypeUseCase;
import com.menko.rh.domain.port.out.ShiftTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ShiftTypeUseCaseImpl implements ShiftTypeUseCase {

    private final ShiftTypeRepository shiftTypeRepository;

    @Override
    public ShiftType createShiftType(CreateShiftTypeCommand command) {
        ShiftType shiftType = ShiftType.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .name(command.name())
                .startTime(command.startTime())
                .endTime(command.endTime())
                .breakDurationMinutes(command.breakDurationMinutes())
                .color(command.color())
                .active(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return shiftTypeRepository.save(shiftType);
    }

    @Override
    public ShiftType updateShiftType(UUID id, UUID filialeId, UpdateShiftTypeCommand command) {
        ShiftType shiftType = findOrThrow(id, filialeId);
        ShiftType updated = shiftType.toBuilder()
                .name(command.name())
                .startTime(command.startTime())
                .endTime(command.endTime())
                .breakDurationMinutes(command.breakDurationMinutes())
                .color(command.color())
                .updatedAt(Instant.now())
                .build();
        return shiftTypeRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public ShiftType getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftType> listByFiliale(UUID filialeId, boolean activeOnly) {
        return shiftTypeRepository.findByFiliale(filialeId, activeOnly);
    }

    @Override
    public ShiftType toggleActive(UUID id, UUID filialeId) {
        ShiftType shiftType = findOrThrow(id, filialeId);
        ShiftType updated = shiftType.toBuilder()
                .active(!shiftType.isActive())
                .updatedAt(Instant.now())
                .build();
        return shiftTypeRepository.save(updated);
    }

    private ShiftType findOrThrow(UUID id, UUID filialeId) {
        return shiftTypeRepository.findById(id)
                .filter(s -> s.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new ShiftTypeNotFoundException(id.toString()));
    }
}
