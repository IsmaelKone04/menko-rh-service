package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.model.DisciplinaryType;
import com.menko.rh.domain.port.out.DisciplinaryTypeRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryTypeJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.DisciplinaryTypeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DisciplinaryTypeRepositoryAdapter implements DisciplinaryTypeRepositoryPort {

    private final DisciplinaryTypeJpaRepository jpaRepository;

    @Override
    public DisciplinaryType save(DisciplinaryType type) {
        return toDomain(jpaRepository.save(toEntity(type)));
    }

    @Override
    public Optional<DisciplinaryType> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<DisciplinaryType> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<DisciplinaryType> findBySanctionCode(DisciplinarySanctionCode code) {
        return jpaRepository.findByCode(code).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private DisciplinaryType toDomain(DisciplinaryTypeJpaEntity e) {
        return DisciplinaryType.builder()
                .id(e.getId())
                .name(e.getName())
                .code(e.getCode())
                .description(e.getDescription())
                .legalDelayDays(e.getLegalDelayDays())
                .active(e.isActive())
                .build();
    }

    private DisciplinaryTypeJpaEntity toEntity(DisciplinaryType t) {
        return DisciplinaryTypeJpaEntity.builder()
                .id(t.getId())
                .name(t.getName())
                .code(t.getCode())
                .description(t.getDescription())
                .legalDelayDays(t.getLegalDelayDays())
                .active(t.isActive())
                .build();
    }
}
