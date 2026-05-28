package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateSkillException;
import com.menko.rh.domain.exception.SkillCategoryNotFoundException;
import com.menko.rh.domain.exception.SkillNotFoundException;
import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.port.in.SkillUseCase;
import com.menko.rh.domain.port.out.SkillRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillUseCaseImpl implements SkillUseCase {

    private final SkillRepositoryPort skillRepository;

    @Override
    @Transactional
    public SkillCategory createCategory(CreateSkillCategoryCommand command) {
        skillRepository.findCategoryByCode(command.code()).ifPresent(existing -> {
            throw new DuplicateSkillException(command.code());
        });

        SkillCategory category = SkillCategory.builder()
                .id(UUID.randomUUID())
                .code(command.code().toUpperCase())
                .label(command.label())
                .type(command.type())
                .description(command.description())
                .active(true)
                .build();

        SkillCategory saved = skillRepository.saveCategory(category);
        log.info("Catégorie compétence créée : code={}, type={}", saved.getCode(), saved.getType());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillCategory> listCategories(boolean activeOnly) {
        return skillRepository.findAllCategories(activeOnly);
    }

    @Override
    @Transactional
    public Skill createSkill(CreateSkillCommand command) {
        skillRepository.findCategoryById(command.categoryId())
                .orElseThrow(() -> new SkillCategoryNotFoundException(command.categoryId().toString()));

        if (skillRepository.existsByCode(command.code())) {
            throw new DuplicateSkillException(command.code());
        }

        Skill skill = Skill.builder()
                .id(UUID.randomUUID())
                .categoryId(command.categoryId())
                .code(command.code().toUpperCase())
                .label(command.label())
                .description(command.description())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Skill saved = skillRepository.save(skill);
        log.info("Compétence créée : code={}, categoryId={}", saved.getCode(), saved.getCategoryId());
        return saved;
    }

    @Override
    @Transactional
    public Skill updateSkill(UpdateSkillCommand command) {
        Skill existing = skillRepository.findById(command.id())
                .orElseThrow(() -> new SkillNotFoundException(command.id()));

        Skill updated = existing.toBuilder()
                .label(command.label())
                .description(command.description())
                .active(command.active())
                .updatedAt(LocalDateTime.now())
                .build();

        return skillRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Skill getById(UUID id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new SkillNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Skill> listSkills(SkillFilter filter, int page, int size) {
        return skillRepository.findByFilters(
                filter.categoryId(),
                filter.type(),
                filter.activeOnly(),
                filter.search(),
                page, size);
    }
}
