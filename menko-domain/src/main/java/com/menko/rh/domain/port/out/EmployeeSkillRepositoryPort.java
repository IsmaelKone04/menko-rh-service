package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EmployeeSkill;
import com.menko.rh.domain.model.PositionRequiredSkill;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeSkillRepositoryPort {

    // --- Compétences employé ---
    EmployeeSkill save(EmployeeSkill employeeSkill);

    Optional<EmployeeSkill> findById(UUID id);

    Optional<EmployeeSkill> findByEmployeeIdAndSkillId(UUID employeeId, UUID skillId);

    List<EmployeeSkill> findByEmployeeId(UUID employeeId);

    void deleteById(UUID id);

    boolean existsByEmployeeIdAndSkillId(UUID employeeId, UUID skillId);

    // --- Compétences requises par poste ---
    void savePositionRequiredSkill(PositionRequiredSkill requiredSkill);

    void deleteAllByPositionId(UUID positionId);

    List<PositionRequiredSkill> findByPositionId(UUID positionId);
}
