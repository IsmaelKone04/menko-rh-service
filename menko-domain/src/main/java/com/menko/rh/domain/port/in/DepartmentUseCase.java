package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Department;

import java.util.List;
import java.util.UUID;

public interface DepartmentUseCase {

    record CreateDepartmentCommand(
            UUID filialeId,
            UUID parentId,
            String nom,
            String code,
            String description,
            UUID createdBy
    ) {}

    record UpdateDepartmentCommand(
            UUID id,
            UUID filialeId,
            String nom,
            String description,
            UUID updatedBy
    ) {}

    Department createDepartment(CreateDepartmentCommand command);

    Department updateDepartment(UpdateDepartmentCommand command);

    Department getById(UUID id, UUID filialeId);

    List<Department> listByFiliale(UUID filialeId, boolean activeOnly);

    List<Department> listChildren(UUID parentId, UUID filialeId);

    void assignManager(UUID departmentId, UUID filialeId, UUID managerUserId, UUID updatedBy);

    void activate(UUID id, UUID filialeId, UUID updatedBy);

    void deactivate(UUID id, UUID filialeId, UUID updatedBy);
}
