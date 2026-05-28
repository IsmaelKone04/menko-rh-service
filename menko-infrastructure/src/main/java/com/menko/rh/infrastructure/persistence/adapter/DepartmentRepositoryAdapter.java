package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Department;
import com.menko.rh.domain.port.out.DepartmentRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.DepartmentJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.DepartmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DepartmentRepositoryAdapter implements DepartmentRepositoryPort {

    private final DepartmentJpaRepository jpaRepository;

    @Override
    public Department save(Department department) {
        return toDomain(jpaRepository.save(toEntity(department)));
    }

    @Override
    public Optional<Department> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Department> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public Optional<Department> findByCodeAndFilialeId(String code, UUID filialeId) {
        return jpaRepository.findByCodeAndFilialeId(code, filialeId).map(this::toDomain);
    }

    @Override
    public boolean existsByCodeAndFilialeId(String code, UUID filialeId) {
        return jpaRepository.existsByCodeAndFilialeId(code, filialeId);
    }

    @Override
    public List<Department> findByFilialeId(UUID filialeId) {
        return jpaRepository.findByFilialeId(filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Department> findByFilialeIdAndActive(UUID filialeId, boolean active) {
        return jpaRepository.findByFilialeIdAndActive(filialeId, active).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Department> findByParentId(UUID parentId, UUID filialeId) {
        return jpaRepository.findByParentIdAndFilialeId(parentId, filialeId).stream().map(this::toDomain).toList();
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private Department toDomain(DepartmentJpaEntity e) {
        return Department.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .parentId(e.getParentId())
                .managerUserId(e.getManagerUserId())
                .nom(e.getNom())
                .code(e.getCode())
                .description(e.getDescription())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }

    private DepartmentJpaEntity toEntity(Department d) {
        return DepartmentJpaEntity.builder()
                .id(d.getId())
                .filialeId(d.getFilialeId())
                .parentId(d.getParentId())
                .managerUserId(d.getManagerUserId())
                .nom(d.getNom())
                .code(d.getCode())
                .description(d.getDescription())
                .active(d.isActive())
                .createdBy(d.getCreatedBy())
                .updatedBy(d.getUpdatedBy())
                .build();
    }
}
