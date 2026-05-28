package com.menko.rh.domain.exception;

import java.util.UUID;

public final class EmployeeSkillNotFoundException extends DomainException {

    public EmployeeSkillNotFoundException(UUID id) {
        super("EMPLOYEE_SKILL_NOT_FOUND", "Compétence employé introuvable : " + id);
    }
}
