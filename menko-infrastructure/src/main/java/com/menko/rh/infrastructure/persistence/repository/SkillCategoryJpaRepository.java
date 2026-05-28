package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.SkillCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillCategoryJpaRepository extends JpaRepository<SkillCategoryJpaEntity, UUID> {

    Optional<SkillCategoryJpaEntity> findByCode(String code);

    List<SkillCategoryJpaEntity> findByActiveTrue();

    List<SkillCategoryJpaEntity> findAll();
}
