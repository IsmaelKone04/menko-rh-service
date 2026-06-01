package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.port.out.CertificationRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.CertificationJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.CertificationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CertificationRepositoryAdapter implements CertificationRepositoryPort {

    private final CertificationJpaRepository jpaRepository;

    @Override
    public Certification save(Certification certification) {
        return toDomain(jpaRepository.save(toEntity(certification)));
    }

    @Override
    public Optional<Certification> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Certification> findByIdAndEmployeeFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndEmployeeFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<Certification> findByEmployee(UUID employeeId, UUID filialeId, int page, int size) {
        Page<CertificationJpaEntity> result =
                jpaRepository.findByEmployee(employeeId, filialeId, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public List<Certification> findExpiringBefore(UUID filialeId, LocalDate before) {
        return jpaRepository.findExpiringBefore(filialeId, before).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private Certification toDomain(CertificationJpaEntity e) {
        return Certification.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .name(e.getName())
                .issuer(e.getIssuer())
                .obtainedDate(e.getObtainedDate())
                .expiryDate(e.getExpiryDate())
                .sessionId(e.getSessionId())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private CertificationJpaEntity toEntity(Certification c) {
        return CertificationJpaEntity.builder()
                .id(c.getId())
                .employeeId(c.getEmployeeId())
                .name(c.getName())
                .issuer(c.getIssuer())
                .obtainedDate(c.getObtainedDate())
                .expiryDate(c.getExpiryDate())
                .sessionId(c.getSessionId())
                .build();
    }
}
