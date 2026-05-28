package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.DepartmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentJpaRepository extends JpaRepository<DepartmentJpaEntity, UUID> {

    Optional<DepartmentJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<DepartmentJpaEntity> findByCodeAndFilialeId(String code, UUID filialeId);

    boolean existsByCodeAndFilialeId(String code, UUID filialeId);

    List<DepartmentJpaEntity> findByFilialeId(UUID filialeId);

    List<DepartmentJpaEntity> findByFilialeIdAndActive(UUID filialeId, boolean active);

    List<DepartmentJpaEntity> findByParentIdAndFilialeId(UUID parentId, UUID filialeId);
}
