package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.FilialeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FilialeJpaRepository extends JpaRepository<FilialeJpaEntity, UUID> {

    Optional<FilialeJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<FilialeJpaEntity> findByActiveTrue();
}
