package com.menko.rh.domain.exception;

public final class SkillCategoryNotFoundException extends DomainException {

    public SkillCategoryNotFoundException(String identifier) {
        super("SKILL_CATEGORY_NOT_FOUND", "Catégorie de compétence introuvable : " + identifier);
    }
}
