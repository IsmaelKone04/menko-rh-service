package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.FilialeConfigJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FilialeConfigJpaRepository extends JpaRepository<FilialeConfigJpaEntity, UUID> {

    Optional<FilialeConfigJpaEntity> findByFilialeId(UUID filialeId);
}
