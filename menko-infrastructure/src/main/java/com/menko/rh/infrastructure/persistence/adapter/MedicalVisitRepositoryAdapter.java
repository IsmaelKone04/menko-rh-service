package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.MedicalVisit;
import com.menko.rh.domain.port.in.MedicalVisitUseCase.VisitFilter;
import com.menko.rh.domain.port.out.MedicalVisitRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.MedicalVisitJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.MedicalVisitJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MedicalVisitRepositoryAdapter implements MedicalVisitRepository {

    private final MedicalVisitJpaRepository jpaRepository;

    @Override
    public MedicalVisit save(MedicalVisit visit) {
        return toDomain(jpaRepository.save(toEntity(visit)));
    }

    @Override
    public Optional<MedicalVisit> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<MedicalVisit> findByEmployee(UUID employeeId, UUID filialeId) {
        return jpaRepository.findByEmployeeIdAndFilialeId(employeeId, filialeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public PagedResult<MedicalVisit> findByFiliale(UUID filialeId, VisitFilter filter, int page, int size) {
        Page<MedicalVisitJpaEntity> result = jpaRepository.findByFilter(
                filialeId,
                filter != null ? filter.employeeId() : null,
                filter != null ? filter.visitType() : null,
                filter != null ? filter.result() : null,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "visitDate")));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public List<MedicalVisit> findExpiring(UUID filialeId, LocalDate before) {
        return jpaRepository.findExpiring(filialeId, before).stream().map(this::toDomain).toList();
    }

    private MedicalVisit toDomain(MedicalVisitJpaEntity e) {
        return MedicalVisit.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .visitDate(e.getVisitDate())
                .visitType(e.getVisitType())
                .result(e.getResult())
                .doctorName(e.getDoctorName())
                .nextVisitDate(e.getNextVisitDate())
                .restrictions(e.getRestrictions())
                .notes(e.getNotes())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private MedicalVisitJpaEntity toEntity(MedicalVisit v) {
        return MedicalVisitJpaEntity.builder()
                .id(v.getId())
                .employeeId(v.getEmployeeId())
                .filialeId(v.getFilialeId())
                .visitDate(v.getVisitDate())
                .visitType(v.getVisitType())
                .result(v.getResult())
                .doctorName(v.getDoctorName())
                .nextVisitDate(v.getNextVisitDate())
                .restrictions(v.getRestrictions())
                .notes(v.getNotes())
                .createdBy(v.getCreatedBy())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }
}
