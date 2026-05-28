package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DepartmentNotFoundException;
import com.menko.rh.domain.model.Department;
import com.menko.rh.domain.port.in.DepartmentUseCase;
import com.menko.rh.domain.port.out.DepartmentRepositoryPort;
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
public class DepartmentUseCaseImpl implements DepartmentUseCase {

    private final DepartmentRepositoryPort departmentRepository;

    @Override
    @Transactional
    public Department createDepartment(CreateDepartmentCommand command) {
        Department department = Department.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .parentId(command.parentId())
                .nom(command.nom())
                .code(command.code().toUpperCase())
                .description(command.description())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(command.createdBy())
                .updatedBy(command.createdBy())
                .build();

        log.info("Creating department code={} in filiale={}", department.getCode(), command.filialeId());
        return departmentRepository.save(department);
    }

    @Override
    @Transactional
    public Department updateDepartment(UpdateDepartmentCommand command) {
        Department existing = departmentRepository.findByIdAndFilialeId(command.id(), command.filialeId())
                .orElseThrow(() -> new DepartmentNotFoundException(command.id().toString()));

        Department updated = existing.toBuilder()
                .nom(command.nom())
                .description(command.description())
                .updatedAt(LocalDateTime.now())
                .updatedBy(command.updatedBy())
                .build();

        return departmentRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Department getById(UUID id, UUID filialeId) {
        return departmentRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new DepartmentNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> listByFiliale(UUID filialeId, boolean activeOnly) {
        if (activeOnly) {
            return departmentRepository.findByFilialeIdAndActive(filialeId, true);
        }
        return departmentRepository.findByFilialeId(filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> listChildren(UUID parentId, UUID filialeId) {
        return departmentRepository.findByParentId(parentId, filialeId);
    }

    @Override
    @Transactional
    public void assignManager(UUID departmentId, UUID filialeId, UUID managerUserId, UUID updatedBy) {
        Department department = departmentRepository.findByIdAndFilialeId(departmentId, filialeId)
                .orElseThrow(() -> new DepartmentNotFoundException(departmentId.toString()));

        department.assignManager(managerUserId, updatedBy);
        departmentRepository.save(department);
        log.info("Manager {} assigned to department {}", managerUserId, departmentId);
    }

    @Override
    @Transactional
    public void activate(UUID id, UUID filialeId, UUID updatedBy) {
        Department department = departmentRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new DepartmentNotFoundException(id.toString()));

        department.activate(updatedBy);
        departmentRepository.save(department);
    }

    @Override
    @Transactional
    public void deactivate(UUID id, UUID filialeId, UUID updatedBy) {
        Department department = departmentRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new DepartmentNotFoundException(id.toString()));

        department.deactivate(updatedBy);
        departmentRepository.save(department);
    }
}
