package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.ShiftType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftTypeRepository {
    ShiftType save(ShiftType shiftType);
    Optional<ShiftType> findById(UUID id);
    List<ShiftType> findByFiliale(UUID filialeId, boolean activeOnly);
    boolean existsByFilialeAndName(UUID filialeId, String name);
}
