package com.menko.rh.domain.exception;

import java.util.UUID;

public final class SkillNotFoundException extends DomainException {

    public SkillNotFoundException(UUID skillId) {
        super("SKILL_NOT_FOUND", "Compétence introuvable : " + skillId);
    }
}
