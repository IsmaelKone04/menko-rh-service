package com.menko.rh.domain.exception;

public final class DuplicateSkillException extends DomainException {

    public DuplicateSkillException(String code) {
        super("DUPLICATE_SKILL", "L'employé possède déjà cette compétence ou le code existe déjà : " + code);
    }
}
