package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.SafetySheet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SafetySheetRepository {
    SafetySheet save(SafetySheet sheet);
    Optional<SafetySheet> findById(UUID id);
    List<SafetySheet> findByFiliale(UUID filialeId, UUID positionId);
}
