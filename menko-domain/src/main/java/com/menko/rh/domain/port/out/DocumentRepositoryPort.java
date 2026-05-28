package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.DocumentCategory;
import com.menko.rh.domain.model.EmployeeDocument;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepositoryPort {

    EmployeeDocument save(EmployeeDocument document);

    Optional<EmployeeDocument> findById(UUID id);

    List<EmployeeDocument> findByEmployee(UUID employeeId, boolean activeOnly);

    List<EmployeeDocument> findByEmployeeAndCategory(UUID employeeId, UUID categoryId, boolean activeOnly);

    /** Passe is_active=FALSE sur toutes les versions actives de cette catégorie pour l'employé. */
    void deactivatePreviousVersions(UUID employeeId, UUID categoryId);

    /** Nombre de versions actives + inactives pour calculer la prochaine version. */
    int countVersions(UUID employeeId, UUID categoryId);

    List<DocumentCategory> findAllCategories();

    Optional<DocumentCategory> findCategoryById(UUID id);

    Optional<DocumentCategory> findCategoryByCode(String code);
}
