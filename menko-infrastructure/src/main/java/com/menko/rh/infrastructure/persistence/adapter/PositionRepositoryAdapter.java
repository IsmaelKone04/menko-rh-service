package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Position;
import com.menko.rh.domain.port.out.PositionRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.PositionJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.PositionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PositionRepositoryAdapter implements PositionRepositoryPort {

    private final PositionJpaRepository jpaRepository;

    @Override
    public Position save(Position position) {
        return toDomain(jpaRepository.save(toEntity(position)));
    }

    @Override
    public Optional<Position> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Position> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public Optional<Position> findByCodeAndFilialeId(String code, UUID filialeId) {
        return jpaRepository.findByCodeAndFilialeId(code, filialeId).map(this::toDomain);
    }

    @Override
    public boolean existsByCodeAndFilialeId(String code, UUID filialeId) {
        return jpaRepository.existsByCodeAndFilialeId(code, filialeId);
    }

    @Override
    public List<Position> findByFilialeId(UUID filialeId) {
        return jpaRepository.findByFilialeId(filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Position> findByFilialeIdAndActive(UUID filialeId, boolean active) {
        return jpaRepository.findByFilialeIdAndActive(filialeId, active).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Position> findByDepartmentId(UUID departmentId, UUID filialeId) {
        return jpaRepository.findByDepartmentIdAndFilialeId(departmentId, filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Position> findByDepartmentIdAndActive(UUID departmentId, UUID filialeId, boolean active) {
        return jpaRepository.findByDepartmentIdAndFilialeIdAndActive(departmentId, filialeId, active).stream().map(this::toDomain).toList();
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private Position toDomain(PositionJpaEntity e) {
        return Position.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .title(e.getTitle())
                .code(e.getCode())
                .description(e.getDescription())
                .responsibilities(e.getResponsibilities())
                .requiredQualifications(e.getRequiredQualifications())
                .level(e.getLevel())
                .minSalary(e.getMinSalary())
                .maxSalary(e.getMaxSalary())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }

    private PositionJpaEntity toEntity(Position p) {
        return PositionJpaEntity.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .departmentId(p.getDepartmentId())
                .title(p.getTitle())
                .code(p.getCode())
                .description(p.getDescription())
                .responsibilities(p.getResponsibilities())
                .requiredQualifications(p.getRequiredQualifications())
                .level(p.getLevel())
                .minSalary(p.getMinSalary())
                .maxSalary(p.getMaxSalary())
                .active(p.isActive())
                .createdBy(p.getCreatedBy())
                .updatedBy(p.getUpdatedBy())
                .build();
    }
}
