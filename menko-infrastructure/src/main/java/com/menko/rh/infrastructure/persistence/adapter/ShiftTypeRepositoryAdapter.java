package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.ShiftType;
import com.menko.rh.domain.port.out.ShiftTypeRepository;
import com.menko.rh.infrastructure.persistence.entity.ShiftTypeJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.ShiftTypeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ShiftTypeRepositoryAdapter implements ShiftTypeRepository {

    private final ShiftTypeJpaRepository jpaRepository;

    @Override
    public ShiftType save(ShiftType shiftType) {
        return toDomain(jpaRepository.save(toEntity(shiftType)));
    }

    @Override
    public Optional<ShiftType> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ShiftType> findByFiliale(UUID filialeId, boolean activeOnly) {
        List<ShiftTypeJpaEntity> entities = activeOnly
                ? jpaRepository.findByFilialeIdAndActive(filialeId, true)
                : jpaRepository.findByFilialeId(filialeId);
        return entities.stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByFilialeAndName(UUID filialeId, String name) {
        return jpaRepository.existsByFilialeIdAndName(filialeId, name);
    }

    private ShiftType toDomain(ShiftTypeJpaEntity e) {
        return ShiftType.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .name(e.getName())
                .startTime(e.getStartTime())
                .endTime(e.getEndTime())
                .breakDurationMinutes(e.getBreakDurationMinutes())
                .color(e.getColor())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private ShiftTypeJpaEntity toEntity(ShiftType s) {
        return ShiftTypeJpaEntity.builder()
                .id(s.getId())
                .filialeId(s.getFilialeId())
                .name(s.getName())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .breakDurationMinutes(s.getBreakDurationMinutes())
                .color(s.getColor())
                .active(s.isActive())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
