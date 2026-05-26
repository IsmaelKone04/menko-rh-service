package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Filiale;
import com.menko.rh.domain.port.out.FilialeRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.FilialeJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.FilialeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FilialeRepositoryAdapter implements FilialeRepositoryPort {

    private final FilialeJpaRepository jpaRepository;

    @Override
    public Filiale save(Filiale filiale) {
        return toDomain(jpaRepository.save(toEntity(filiale)));
    }

    @Override
    public Optional<Filiale> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Filiale> findByCode(String code) {
        return jpaRepository.findByCode(code).map(this::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code);
    }

    @Override
    public List<Filiale> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Filiale> findAllActive() {
        return jpaRepository.findByActiveTrue().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Filiale toDomain(FilialeJpaEntity e) {
        return Filiale.builder()
                .id(e.getId())
                .code(e.getCode())
                .nom(e.getNom())
                .description(e.getDescription())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private FilialeJpaEntity toEntity(Filiale f) {
        return FilialeJpaEntity.builder()
                .id(f.getId())
                .code(f.getCode())
                .nom(f.getNom())
                .description(f.getDescription())
                .active(f.isActive())
                .build();
    }
}
