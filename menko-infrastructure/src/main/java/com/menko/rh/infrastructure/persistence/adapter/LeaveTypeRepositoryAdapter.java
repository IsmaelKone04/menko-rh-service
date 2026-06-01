package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.LeaveType;
import com.menko.rh.domain.port.out.LeaveTypeRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.LeaveTypeJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.LeaveTypeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LeaveTypeRepositoryAdapter implements LeaveTypeRepositoryPort {

    private final LeaveTypeJpaRepository leaveTypeJpaRepository;

    @Override
    public LeaveType save(LeaveType leaveType) {
        return toDomain(leaveTypeJpaRepository.save(toEntity(leaveType)));
    }

    @Override
    public Optional<LeaveType> findById(UUID id) {
        return leaveTypeJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<LeaveType> findByCode(String code) {
        return leaveTypeJpaRepository.findByCode(code).map(this::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return leaveTypeJpaRepository.existsByCode(code);
    }

    @Override
    public List<LeaveType> findAll(boolean activeOnly) {
        if (activeOnly) {
            return leaveTypeJpaRepository.findByActive(true).stream().map(this::toDomain).toList();
        }
        return leaveTypeJpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    // ---- Mappers ----

    private LeaveType toDomain(LeaveTypeJpaEntity e) {
        return LeaveType.builder()
                .id(e.getId())
                .code(e.getCode())
                .label(e.getLabel())
                .paid(e.isPaid())
                .requiresMedicalCertificate(e.isRequiresMedicalCertificate())
                .maxDaysPerYear(e.getMaxDaysPerYear())
                .defaultDays(e.getDefaultDays())
                .active(e.isActive())
                .build();
    }

    private LeaveTypeJpaEntity toEntity(LeaveType lt) {
        return LeaveTypeJpaEntity.builder()
                .id(lt.getId())
                .code(lt.getCode())
                .label(lt.getLabel())
                .paid(lt.isPaid())
                .requiresMedicalCertificate(lt.isRequiresMedicalCertificate())
                .maxDaysPerYear(lt.getMaxDaysPerYear())
                .defaultDays(lt.getDefaultDays())
                .active(lt.isActive())
                .build();
    }
}
