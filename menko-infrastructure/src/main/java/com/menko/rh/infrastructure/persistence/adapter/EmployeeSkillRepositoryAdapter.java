package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EmployeeSkill;
import com.menko.rh.domain.model.PositionRequiredSkill;
import com.menko.rh.domain.port.out.EmployeeSkillRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.EmployeeSkillJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.PositionRequiredSkillJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EmployeeSkillJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.PositionRequiredSkillJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EmployeeSkillRepositoryAdapter implements EmployeeSkillRepositoryPort {

    private final EmployeeSkillJpaRepository         employeeSkillJpaRepository;
    private final PositionRequiredSkillJpaRepository positionRequiredSkillJpaRepository;

    @Override
    public EmployeeSkill save(EmployeeSkill employeeSkill) {
        return toDomain(employeeSkillJpaRepository.save(toEntity(employeeSkill)));
    }

    @Override
    public Optional<EmployeeSkill> findById(UUID id) {
        return employeeSkillJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<EmployeeSkill> findByEmployeeIdAndSkillId(UUID employeeId, UUID skillId) {
        return employeeSkillJpaRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .map(this::toDomain);
    }

    @Override
    public List<EmployeeSkill> findByEmployeeId(UUID employeeId) {
        return employeeSkillJpaRepository.findByEmployeeId(employeeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        employeeSkillJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmployeeIdAndSkillId(UUID employeeId, UUID skillId) {
        return employeeSkillJpaRepository.existsByEmployeeIdAndSkillId(employeeId, skillId);
    }

    @Override
    public void savePositionRequiredSkill(PositionRequiredSkill requiredSkill) {
        positionRequiredSkillJpaRepository.save(toRequiredSkillEntity(requiredSkill));
    }

    @Override
    public void deleteAllByPositionId(UUID positionId) {
        positionRequiredSkillJpaRepository.deleteByPositionId(positionId);
    }

    @Override
    public List<PositionRequiredSkill> findByPositionId(UUID positionId) {
        return positionRequiredSkillJpaRepository.findByIdPositionId(positionId)
                .stream().map(this::toRequiredSkillDomain).toList();
    }

    // ---- Mappers ----

    private EmployeeSkill toDomain(EmployeeSkillJpaEntity e) {
        return EmployeeSkill.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .skillId(e.getSkillId())
                .currentLevel(e.getCurrentLevel())
                .notes(e.getNotes())
                .validatedBy(e.getValidatedBy())
                .validatedAt(e.getValidatedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }

    private EmployeeSkillJpaEntity toEntity(EmployeeSkill es) {
        return EmployeeSkillJpaEntity.builder()
                .id(es.getId())
                .employeeId(es.getEmployeeId())
                .skillId(es.getSkillId())
                .currentLevel(es.getCurrentLevel())
                .notes(es.getNotes())
                .validatedBy(es.getValidatedBy())
                .validatedAt(es.getValidatedAt())
                .createdBy(es.getCreatedBy())
                .updatedBy(es.getUpdatedBy())
                .build();
    }

    private PositionRequiredSkill toRequiredSkillDomain(PositionRequiredSkillJpaEntity e) {
        return new PositionRequiredSkill(
                e.getId().getPositionId(),
                e.getId().getSkillId(),
                e.getRequiredLevel());
    }

    private PositionRequiredSkillJpaEntity toRequiredSkillEntity(PositionRequiredSkill rs) {
        return PositionRequiredSkillJpaEntity.builder()
                .id(new PositionRequiredSkillJpaEntity.PositionSkillId(rs.positionId(), rs.skillId()))
                .requiredLevel(rs.requiredLevel())
                .build();
    }
}
