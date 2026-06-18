package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmployeeUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.*;
import com.menko.rh.presentation.rest.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/employees")
@Tag(name = "Employés", description = "Gestion des employés par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeUseCase employeeUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un employé")
    public ResponseEntity<ApiResponse<EmployeeResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Employee employee = employeeUseCase.createEmployee(new EmployeeUseCase.CreateEmployeeCommand(
                request.userId(), filialeId, request.departmentId(), request.positionId(),
                request.managerId(), request.firstName(), request.lastName(),
                request.dateOfBirth(), request.gender(), request.nationality(),
                request.qualificationLevel(),
                request.nationalId(), request.cnpsNumber(), request.professionalEmail(),
                request.personalEmail(), request.phonePrimary(), request.phoneSecondary(),
                request.address(), request.city(), request.country(),
                request.hireDate(), request.contractType(), request.contractStartDate(),
                request.contractEndDate(), request.probationEndDate()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Employé créé", toResponse(employee)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier les informations personnelles d'un employé")
    public ResponseEntity<ApiResponse<EmployeeResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Employee employee = employeeUseCase.updateEmployee(new EmployeeUseCase.UpdateEmployeeCommand(
                id, filialeId, request.firstName(), request.lastName(),
                request.dateOfBirth(), request.gender(), request.nationality(),
                request.qualificationLevel(),
                request.nationalId(), request.cnpsNumber(), request.personalEmail(),
                request.phonePrimary(), request.phoneSecondary(),
                request.address(), request.city(), request.country(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Employé mis à jour", toResponse(employee)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir un employé par ID")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(employeeUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les employés d'une filiale avec filtres")
    public ResponseEntity<ApiResponse<PageResponse<EmployeeResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID positionId,
            @RequestParam(required = false) EmploymentStatus status,
            @RequestParam(required = false) ContractType contractType,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastName,asc") String sort,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Employee> result = employeeUseCase.listByFiliale(
                new EmployeeUseCase.EmployeeFilter(filialeId, departmentId, positionId, status, contractType, search),
                page, size, sort);
        List<EmployeeResponse> content = result.content().stream()
                .map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(content, page, size, result.totalElements(), result.totalPages())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Supprimer un employé")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        employeeUseCase.delete(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Employé supprimé"));
    }

    @PostMapping("/{id}/promote")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Promouvoir un employé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> promote(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody PromoteEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.promote(new EmployeeUseCase.PromoteCommand(
                id, filialeId, request.newPositionId(), request.newDepartmentId(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Promotion enregistrée", toCareerResponse(history)));
    }

    @PostMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Muter un employé vers une autre filiale")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> transfer(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody TransferEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.transfer(new EmployeeUseCase.TransferCommand(
                id, request.newFilialeId(), request.newDepartmentId(),
                request.newPositionId(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Mutation enregistrée", toCareerResponse(history)));
    }

    @PostMapping("/{id}/change-contract")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier le type de contrat d'un employé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> changeContract(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ChangeContractRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.changeContract(new EmployeeUseCase.ChangeContractCommand(
                id, filialeId, request.newContractType(), request.newEndDate(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Contrat modifié", toCareerResponse(history)));
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Suspendre un employé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> suspend(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.suspend(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Employé suspendu", toCareerResponse(history)));
    }

    @PostMapping("/{id}/on-leave")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Mettre un employé en congé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> goOnLeave(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.goOnLeave(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Employé mis en congé", toCareerResponse(history)));
    }

    @PostMapping("/{id}/return-from-leave")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Retour de congé d'un employé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> returnFromLeave(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.returnFromLeave(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Retour de congé enregistré", toCareerResponse(history)));
    }

    @PostMapping("/{id}/end-probation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Terminer la période d'essai")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> endProbation(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.endProbation(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Période d'essai terminée", toCareerResponse(history)));
    }

    @PostMapping("/{id}/terminate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Mettre fin au contrat d'un employé")
    public ResponseEntity<ApiResponse<CareerHistoryResponse>> terminate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody TerminateEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        CareerHistory history = employeeUseCase.terminate(new EmployeeUseCase.TerminateCommand(
                id, filialeId, request.terminationDate(), request.terminationReason(),
                request.changeType(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Fin de contrat enregistrée", toCareerResponse(history)));
    }

    @GetMapping("/{id}/career-history")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Consulter l'historique de carrière d'un employé")
    public ResponseEntity<ApiResponse<List<CareerHistoryResponse>>> listCareerHistory(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<CareerHistoryResponse> history = employeeUseCase.listCareerHistory(id, filialeId)
                .stream().map(this::toCareerResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(history));
    }

    private EmployeeResponse toResponse(Employee e) {
        return EmployeeResponse.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .positionId(e.getPositionId())
                .managerId(e.getManagerId())
                .employeeNumber(e.getEmployeeNumber())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .fullName(e.getFullName())
                .dateOfBirth(e.getDateOfBirth())
                .gender(e.getGender())
                .nationality(e.getNationality())
                .qualificationLevel(e.getQualificationLevel())
                .nationalId(e.getNationalId())
                .cnpsNumber(e.getCnpsNumber())
                .professionalEmail(e.getProfessionalEmail())
                .personalEmail(e.getPersonalEmail())
                .phonePrimary(e.getPhonePrimary())
                .phoneSecondary(e.getPhoneSecondary())
                .address(e.getAddress())
                .city(e.getCity())
                .country(e.getCountry())
                .hireDate(e.getHireDate())
                .contractType(e.getContractType())
                .contractStartDate(e.getContractStartDate())
                .contractEndDate(e.getContractEndDate())
                .probationEndDate(e.getProbationEndDate())
                .employmentStatus(e.getEmploymentStatus())
                .terminationDate(e.getTerminationDate())
                .terminationReason(e.getTerminationReason())
                .photoUrl(e.getPhotoUrl())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private CareerHistoryResponse toCareerResponse(CareerHistory h) {
        return CareerHistoryResponse.builder()
                .id(h.getId())
                .employeeId(h.getEmployeeId())
                .changeType(h.getChangeType())
                .effectiveDate(h.getEffectiveDate())
                .filialeFromId(h.getFilialeFromId())
                .departmentFromId(h.getDepartmentFromId())
                .positionFromId(h.getPositionFromId())
                .contractTypeFrom(h.getContractTypeFrom())
                .employmentStatusFrom(h.getEmploymentStatusFrom())
                .salaryFrom(h.getSalaryFrom())
                .filialeToId(h.getFilialeToId())
                .departmentToId(h.getDepartmentToId())
                .positionToId(h.getPositionToId())
                .contractTypeTo(h.getContractTypeTo())
                .employmentStatusTo(h.getEmploymentStatusTo())
                .salaryTo(h.getSalaryTo())
                .notes(h.getNotes())
                .approvedBy(h.getApprovedBy())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
