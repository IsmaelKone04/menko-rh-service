package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.DocumentCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentCategoryJpaRepository extends JpaRepository<DocumentCategoryJpaEntity, UUID> {

    Optional<DocumentCategoryJpaEntity> findByCode(String code);

    List<DocumentCategoryJpaEntity> findByActiveTrue();
}
