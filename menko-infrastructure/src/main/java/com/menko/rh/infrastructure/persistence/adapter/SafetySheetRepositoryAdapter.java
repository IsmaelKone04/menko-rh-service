package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.SafetySheet;
import com.menko.rh.domain.port.out.SafetySheetRepository;
import com.menko.rh.infrastructure.persistence.entity.SafetySheetJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.SafetySheetJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SafetySheetRepositoryAdapter implements SafetySheetRepository {

    private final SafetySheetJpaRepository jpaRepository;

    @Override
    public SafetySheet save(SafetySheet sheet) {
        return toDomain(jpaRepository.save(toEntity(sheet)));
    }

    @Override
    public Optional<SafetySheet> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SafetySheet> findByFiliale(UUID filialeId, UUID positionId) {
        return jpaRepository.findByFilialeAndPosition(filialeId, positionId)
                .stream().map(this::toDomain).toList();
    }

    private SafetySheet toDomain(SafetySheetJpaEntity e) {
        return SafetySheet.builder()
                .id(e.getId())
                .positionId(e.getPositionId())
                .filialeId(e.getFilialeId())
                .title(e.getTitle())
                .risks(e.getRisks())
                .protectiveEquipment(e.getProtectiveEquipment())
                .emergencyProcedures(e.getEmergencyProcedures())
                .specificInstructions(e.getSpecificInstructions())
                .version(e.getVersion())
                .active(e.isActive())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private SafetySheetJpaEntity toEntity(SafetySheet s) {
        return SafetySheetJpaEntity.builder()
                .id(s.getId())
                .positionId(s.getPositionId())
                .filialeId(s.getFilialeId())
                .title(s.getTitle())
                .risks(s.getRisks())
                .protectiveEquipment(s.getProtectiveEquipment())
                .emergencyProcedures(s.getEmergencyProcedures())
                .specificInstructions(s.getSpecificInstructions())
                .version(s.getVersion())
                .active(s.isActive())
                .createdBy(s.getCreatedBy())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
