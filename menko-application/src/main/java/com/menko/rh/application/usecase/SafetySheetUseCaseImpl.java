package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.SafetySheetNotFoundException;
import com.menko.rh.domain.model.SafetySheet;
import com.menko.rh.domain.port.in.SafetySheetUseCase;
import com.menko.rh.domain.port.out.SafetySheetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SafetySheetUseCaseImpl implements SafetySheetUseCase {

    private final SafetySheetRepository safetySheetRepository;

    @Override
    public SafetySheet createSheet(CreateSheetCommand command) {
        SafetySheet sheet = SafetySheet.builder()
                .id(UUID.randomUUID())
                .positionId(command.positionId())
                .filialeId(command.filialeId())
                .title(command.title())
                .risks(command.risks())
                .protectiveEquipment(command.protectiveEquipment())
                .emergencyProcedures(command.emergencyProcedures())
                .specificInstructions(command.specificInstructions())
                .version(1)
                .active(true)
                .createdBy(command.createdBy())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return safetySheetRepository.save(sheet);
    }

    @Override
    public SafetySheet updateSheet(UUID id, UUID filialeId, UpdateSheetCommand command) {
        SafetySheet sheet = findOrThrow(id, filialeId);
        SafetySheet updated = sheet.toBuilder()
                .title(command.title())
                .risks(command.risks())
                .protectiveEquipment(command.protectiveEquipment())
                .emergencyProcedures(command.emergencyProcedures())
                .specificInstructions(command.specificInstructions())
                .version(sheet.getVersion() + 1)
                .updatedAt(Instant.now())
                .build();
        return safetySheetRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public SafetySheet getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SafetySheet> listByFiliale(UUID filialeId, UUID positionId) {
        return safetySheetRepository.findByFiliale(filialeId, positionId);
    }

    @Override
    public SafetySheet archiveSheet(UUID id, UUID filialeId) {
        SafetySheet sheet = findOrThrow(id, filialeId);
        SafetySheet updated = sheet.toBuilder()
                .active(false)
                .updatedAt(Instant.now())
                .build();
        return safetySheetRepository.save(updated);
    }

    private SafetySheet findOrThrow(UUID id, UUID filialeId) {
        return safetySheetRepository.findById(id)
                .filter(s -> s.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new SafetySheetNotFoundException(id.toString()));
    }
}
