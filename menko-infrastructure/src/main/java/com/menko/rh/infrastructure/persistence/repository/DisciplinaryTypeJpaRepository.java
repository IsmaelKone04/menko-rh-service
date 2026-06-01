package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.infrastructure.persistence.entity.DisciplinaryTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DisciplinaryTypeJpaRepository extends JpaRepository<DisciplinaryTypeJpaEntity, UUID> {

    List<DisciplinaryTypeJpaEntity> findByCode(DisciplinarySanctionCode code);

    List<DisciplinaryTypeJpaEntity> findByActiveTrue();
}
