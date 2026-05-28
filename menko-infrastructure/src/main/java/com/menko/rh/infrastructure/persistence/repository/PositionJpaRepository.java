package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.PositionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionJpaRepository extends JpaRepository<PositionJpaEntity, UUID> {

    Optional<PositionJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<PositionJpaEntity> findByCodeAndFilialeId(String code, UUID filialeId);

    boolean existsByCodeAndFilialeId(String code, UUID filialeId);

    List<PositionJpaEntity> findByFilialeId(UUID filialeId);

    List<PositionJpaEntity> findByFilialeIdAndActive(UUID filialeId, boolean active);

    List<PositionJpaEntity> findByDepartmentIdAndFilialeId(UUID departmentId, UUID filialeId);

    List<PositionJpaEntity> findByDepartmentIdAndFilialeIdAndActive(UUID departmentId, UUID filialeId, boolean active);
}
