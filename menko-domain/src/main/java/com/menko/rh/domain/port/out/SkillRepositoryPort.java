package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.model.SkillType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillRepositoryPort {

    // --- Catégories ---
    SkillCategory saveCategory(SkillCategory category);

    Optional<SkillCategory> findCategoryById(UUID id);

    Optional<SkillCategory> findCategoryByCode(String code);

    List<SkillCategory> findAllCategories(boolean activeOnly);

    // --- Compétences ---
    Skill save(Skill skill);

    Optional<Skill> findById(UUID id);

    Optional<Skill> findByCode(String code);

    boolean existsByCode(String code);

    List<Skill> findByCategoryId(UUID categoryId, boolean activeOnly);

    List<Skill> findAll(SkillType type, boolean activeOnly);

    List<Skill> searchByLabel(String query, boolean activeOnly);

    long count(SkillType type, UUID categoryId, boolean activeOnly);

    PagedResult<Skill> findByFilters(UUID categoryId, SkillType type,
                                     boolean activeOnly, String search,
                                     int page, int size);
}
