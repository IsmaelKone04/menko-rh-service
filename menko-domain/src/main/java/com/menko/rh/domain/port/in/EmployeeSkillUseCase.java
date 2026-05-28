package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.EmployeeSkill;
import com.menko.rh.domain.model.PositionRequiredSkill;
import com.menko.rh.domain.valueobject.GapAnalysis;

import java.util.List;
import java.util.UUID;

public interface EmployeeSkillUseCase {

    record AddEmployeeSkillCommand(
            UUID   employeeId,
            UUID   filialeId,
            UUID   skillId,
            int    currentLevel,
            String notes,
            UUID   addedBy
    ) {}

    record UpdateEmployeeSkillCommand(
            UUID   id,
            UUID   employeeId,
            UUID   filialeId,
            int    currentLevel,
            String notes,
            UUID   updatedBy
    ) {}

    record RequiredSkillItem(UUID skillId, int requiredLevel) {}

    record SetPositionSkillsCommand(
            UUID                    positionId,
            UUID                    filialeId,
            List<RequiredSkillItem> skills
    ) {}

    EmployeeSkill addSkill(AddEmployeeSkillCommand command);

    EmployeeSkill updateSkill(UpdateEmployeeSkillCommand command);

    void removeSkill(UUID id, UUID employeeId, UUID filialeId);

    List<EmployeeSkill> listByEmployee(UUID employeeId, UUID filialeId);

    GapAnalysis gapAnalysis(UUID employeeId, UUID positionId, UUID filialeId);

    void setPositionRequiredSkills(SetPositionSkillsCommand command);

    List<PositionRequiredSkill> getPositionRequiredSkills(UUID positionId);
}
