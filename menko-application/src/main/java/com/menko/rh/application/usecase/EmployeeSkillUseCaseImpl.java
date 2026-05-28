package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateSkillException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.exception.EmployeeSkillNotFoundException;
import com.menko.rh.domain.exception.SkillNotFoundException;
import com.menko.rh.domain.model.EmployeeSkill;
import com.menko.rh.domain.model.PositionRequiredSkill;
import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.port.in.EmployeeSkillUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeSkillRepositoryPort;
import com.menko.rh.domain.port.out.SkillRepositoryPort;
import com.menko.rh.domain.valueobject.GapAnalysis;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeSkillUseCaseImpl implements EmployeeSkillUseCase {

    private final EmployeeSkillRepositoryPort employeeSkillRepository;
    private final EmployeeRepositoryPort      employeeRepository;
    private final SkillRepositoryPort         skillRepository;

    @Override
    @Transactional
    public EmployeeSkill addSkill(AddEmployeeSkillCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());

        skillRepository.findById(command.skillId())
                .orElseThrow(() -> new SkillNotFoundException(command.skillId()));

        if (employeeSkillRepository.existsByEmployeeIdAndSkillId(command.employeeId(), command.skillId())) {
            throw new DuplicateSkillException(command.skillId().toString());
        }

        validateLevel(command.currentLevel());

        EmployeeSkill skill = EmployeeSkill.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .skillId(command.skillId())
                .currentLevel(command.currentLevel())
                .notes(command.notes())
                .createdBy(command.addedBy())
                .updatedBy(command.addedBy())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        EmployeeSkill saved = employeeSkillRepository.save(skill);
        log.info("Compétence ajoutée à l'employé: employeeId={}, skillId={}, level={}",
                command.employeeId(), command.skillId(), command.currentLevel());
        return saved;
    }

    @Override
    @Transactional
    public EmployeeSkill updateSkill(UpdateEmployeeSkillCommand command) {
        validateEmployee(command.employeeId(), command.filialeId());
        validateLevel(command.currentLevel());

        EmployeeSkill existing = employeeSkillRepository.findById(command.id())
                .filter(es -> es.getEmployeeId().equals(command.employeeId()))
                .orElseThrow(() -> new EmployeeSkillNotFoundException(command.id()));

        EmployeeSkill updated = existing.toBuilder()
                .currentLevel(command.currentLevel())
                .notes(command.notes())
                .updatedBy(command.updatedBy())
                .updatedAt(LocalDateTime.now())
                .build();

        return employeeSkillRepository.save(updated);
    }

    @Override
    @Transactional
    public void removeSkill(UUID id, UUID employeeId, UUID filialeId) {
        validateEmployee(employeeId, filialeId);

        employeeSkillRepository.findById(id)
                .filter(es -> es.getEmployeeId().equals(employeeId))
                .orElseThrow(() -> new EmployeeSkillNotFoundException(id));

        employeeSkillRepository.deleteById(id);
        log.info("Compétence supprimée de l'employé: id={}, employeeId={}", id, employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSkill> listByEmployee(UUID employeeId, UUID filialeId) {
        validateEmployee(employeeId, filialeId);
        return employeeSkillRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public GapAnalysis gapAnalysis(UUID employeeId, UUID positionId, UUID filialeId) {
        validateEmployee(employeeId, filialeId);

        List<PositionRequiredSkill> required = employeeSkillRepository.findByPositionId(positionId);
        List<EmployeeSkill> acquired = employeeSkillRepository.findByEmployeeId(employeeId);

        Map<UUID, Integer> acquiredMap = acquired.stream()
                .collect(Collectors.toMap(EmployeeSkill::getSkillId, EmployeeSkill::getCurrentLevel));

        List<GapAnalysis.GapItem> items = required.stream().map(req -> {
            int current = acquiredMap.getOrDefault(req.skillId(), 0);
            int gap = req.requiredLevel() - current;
            boolean isAcquired = current > 0;
            Skill skill = skillRepository.findById(req.skillId())
                    .orElseThrow(() -> new SkillNotFoundException(req.skillId()));
            return new GapAnalysis.GapItem(
                    req.skillId(),
                    skill.getCode(),
                    skill.getLabel(),
                    req.requiredLevel(),
                    current,
                    gap,
                    isAcquired
            );
        }).toList();

        long met = items.stream().filter(i -> i.gap() <= 0).count();
        double coverage = required.isEmpty() ? 100.0 : (double) met / required.size() * 100.0;

        return new GapAnalysis(employeeId, positionId, items, coverage);
    }

    @Override
    @Transactional
    public void setPositionRequiredSkills(SetPositionSkillsCommand command) {
        for (EmployeeSkillUseCase.RequiredSkillItem item : command.skills()) {
            validateLevel(item.requiredLevel());
        }

        employeeSkillRepository.deleteAllByPositionId(command.positionId());

        for (EmployeeSkillUseCase.RequiredSkillItem item : command.skills()) {
            skillRepository.findById(item.skillId())
                    .orElseThrow(() -> new SkillNotFoundException(item.skillId()));
            employeeSkillRepository.savePositionRequiredSkill(
                    new PositionRequiredSkill(command.positionId(), item.skillId(), item.requiredLevel()));
        }

        log.info("Compétences requises définies pour le poste: positionId={}, count={}",
                command.positionId(), command.skills().size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PositionRequiredSkill> getPositionRequiredSkills(UUID positionId) {
        return employeeSkillRepository.findByPositionId(positionId);
    }

    // ---- Helpers ----

    private void validateEmployee(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
    }

    private void validateLevel(int level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Le niveau doit être compris entre 1 et 5");
        }
    }
}
