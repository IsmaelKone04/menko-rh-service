package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.model.SkillType;
import com.menko.rh.domain.port.out.SkillRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.SkillCategoryJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.SkillJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.SkillCategoryJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.SkillJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SkillRepositoryAdapter implements SkillRepositoryPort {

    private final SkillJpaRepository         skillJpaRepository;
    private final SkillCategoryJpaRepository categoryJpaRepository;

    // ---- Catégories ----

    @Override
    public SkillCategory saveCategory(SkillCategory category) {
        return toCategoryDomain(categoryJpaRepository.save(toCategoryEntity(category)));
    }

    @Override
    public Optional<SkillCategory> findCategoryById(UUID id) {
        return categoryJpaRepository.findById(id).map(this::toCategoryDomain);
    }

    @Override
    public Optional<SkillCategory> findCategoryByCode(String code) {
        return categoryJpaRepository.findByCode(code).map(this::toCategoryDomain);
    }

    @Override
    public List<SkillCategory> findAllCategories(boolean activeOnly) {
        if (activeOnly) {
            return categoryJpaRepository.findByActiveTrue().stream().map(this::toCategoryDomain).toList();
        }
        return categoryJpaRepository.findAll().stream().map(this::toCategoryDomain).toList();
    }

    // ---- Compétences ----

    @Override
    public Skill save(Skill skill) {
        return toDomain(skillJpaRepository.save(toEntity(skill)));
    }

    @Override
    public Optional<Skill> findById(UUID id) {
        return skillJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Skill> findByCode(String code) {
        return skillJpaRepository.findByCode(code).map(this::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return skillJpaRepository.existsByCode(code);
    }

    @Override
    public List<Skill> findByCategoryId(UUID categoryId, boolean activeOnly) {
        return skillJpaRepository.findByCategoryIdAndActive(categoryId, activeOnly)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Skill> findAll(SkillType type, boolean activeOnly) {
        Page<SkillJpaEntity> page = skillJpaRepository.findByFilters(
                null, type, activeOnly, null,
                PageRequest.of(0, Integer.MAX_VALUE, Sort.by("label")));
        return page.getContent().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Skill> searchByLabel(String query, boolean activeOnly) {
        Page<SkillJpaEntity> page = skillJpaRepository.findByFilters(
                null, null, activeOnly, query,
                PageRequest.of(0, 50, Sort.by("label")));
        return page.getContent().stream().map(this::toDomain).toList();
    }

    @Override
    public long count(SkillType type, UUID categoryId, boolean activeOnly) {
        return skillJpaRepository.countByFilters(categoryId, type, activeOnly);
    }

    @Override
    public PagedResult<Skill> findByFilters(UUID categoryId, SkillType type,
                                             boolean activeOnly, String search,
                                             int page, int size) {
        Page<SkillJpaEntity> result = skillJpaRepository.findByFilters(
                categoryId, type, activeOnly, search,
                PageRequest.of(page, size, Sort.by("label")));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    // ---- Mappers ----

    private Skill toDomain(SkillJpaEntity e) {
        return Skill.builder()
                .id(e.getId())
                .categoryId(e.getCategoryId())
                .code(e.getCode())
                .label(e.getLabel())
                .description(e.getDescription())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private SkillJpaEntity toEntity(Skill s) {
        return SkillJpaEntity.builder()
                .id(s.getId())
                .categoryId(s.getCategoryId())
                .code(s.getCode())
                .label(s.getLabel())
                .description(s.getDescription())
                .active(s.isActive())
                .build();
    }

    private SkillCategory toCategoryDomain(SkillCategoryJpaEntity e) {
        return SkillCategory.builder()
                .id(e.getId())
                .code(e.getCode())
                .label(e.getLabel())
                .type(e.getType())
                .description(e.getDescription())
                .active(e.isActive())
                .build();
    }

    private SkillCategoryJpaEntity toCategoryEntity(SkillCategory c) {
        return SkillCategoryJpaEntity.builder()
                .id(c.getId())
                .code(c.getCode())
                .label(c.getLabel())
                .type(c.getType())
                .description(c.getDescription())
                .active(c.isActive())
                .build();
    }
}
