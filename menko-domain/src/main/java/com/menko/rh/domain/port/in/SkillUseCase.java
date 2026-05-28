package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.model.SkillType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.UUID;

public interface SkillUseCase {

    record CreateSkillCategoryCommand(
            String    code,
            String    label,
            SkillType type,
            String    description
    ) {}

    record CreateSkillCommand(
            UUID   categoryId,
            String code,
            String label,
            String description
    ) {}

    record UpdateSkillCommand(
            UUID    id,
            String  label,
            String  description,
            boolean active
    ) {}

    record SkillFilter(
            UUID      categoryId,
            SkillType type,
            boolean   activeOnly,
            String    search
    ) {}

    SkillCategory createCategory(CreateSkillCategoryCommand command);

    List<SkillCategory> listCategories(boolean activeOnly);

    Skill createSkill(CreateSkillCommand command);

    Skill updateSkill(UpdateSkillCommand command);

    Skill getById(UUID id);

    PagedResult<Skill> listSkills(SkillFilter filter, int page, int size);
}
