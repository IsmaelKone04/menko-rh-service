package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.EmployeeSkillJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeSkillJpaRepository extends JpaRepository<EmployeeSkillJpaEntity, UUID> {

    List<EmployeeSkillJpaEntity> findByEmployeeId(UUID employeeId);

    Optional<EmployeeSkillJpaEntity> findByEmployeeIdAndSkillId(UUID employeeId, UUID skillId);

    boolean existsByEmployeeIdAndSkillId(UUID employeeId, UUID skillId);
}
