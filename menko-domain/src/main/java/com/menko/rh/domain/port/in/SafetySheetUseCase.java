package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.SafetySheet;

import java.util.List;
import java.util.UUID;

public interface SafetySheetUseCase {

    SafetySheet createSheet(CreateSheetCommand command);

    SafetySheet updateSheet(UUID id, UUID filialeId, UpdateSheetCommand command);

    SafetySheet getById(UUID id, UUID filialeId);

    List<SafetySheet> listByFiliale(UUID filialeId, UUID positionId);

    SafetySheet archiveSheet(UUID id, UUID filialeId);

    record CreateSheetCommand(
            UUID   positionId,
            UUID   filialeId,
            String title,
            String risks,
            String protectiveEquipment,
            String emergencyProcedures,
            String specificInstructions,
            UUID   createdBy
    ) {}

    record UpdateSheetCommand(
            String title,
            String risks,
            String protectiveEquipment,
            String emergencyProcedures,
            String specificInstructions
    ) {}
}
