package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.ShiftTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShiftTypeJpaRepository extends JpaRepository<ShiftTypeJpaEntity, UUID> {
    List<ShiftTypeJpaEntity> findByFilialeId(UUID filialeId);
    List<ShiftTypeJpaEntity> findByFilialeIdAndActive(UUID filialeId, boolean active);
    boolean existsByFilialeIdAndName(UUID filialeId, String name);
}
