package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.LeaveBalance;
import com.menko.rh.domain.port.out.LeaveBalanceRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.LeaveBalanceJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.LeaveBalanceJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LeaveBalanceRepositoryAdapter implements LeaveBalanceRepositoryPort {

    private final LeaveBalanceJpaRepository leaveBalanceJpaRepository;

    @Override
    public LeaveBalance save(LeaveBalance leaveBalance) {
        return toDomain(leaveBalanceJpaRepository.save(toEntity(leaveBalance)));
    }

    @Override
    public Optional<LeaveBalance> findByEmployeeAndTypeAndYear(UUID employeeId, UUID leaveTypeId, int year) {
        return leaveBalanceJpaRepository
                .findByEmployeeIdAndLeaveTypeIdAndYear(employeeId, leaveTypeId, year)
                .map(this::toDomain);
    }

    @Override
    public List<LeaveBalance> findByEmployeeAndYear(UUID employeeId, int year) {
        return leaveBalanceJpaRepository.findByEmployeeIdAndYear(employeeId, year)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<LeaveBalance> findByFilialeAndYear(UUID filialeId, int year) {
        return leaveBalanceJpaRepository.findByLeaveTypeIdAndYear(filialeId, year)
                .stream().map(this::toDomain).toList();
    }

    // ---- Mappers ----

    private LeaveBalance toDomain(LeaveBalanceJpaEntity e) {
        return LeaveBalance.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .leaveTypeId(e.getLeaveTypeId())
                .year(e.getYear())
                .totalDays(e.getTotalDays())
                .usedDays(e.getUsedDays())
                .pendingDays(e.getPendingDays())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private LeaveBalanceJpaEntity toEntity(LeaveBalance lb) {
        return LeaveBalanceJpaEntity.builder()
                .id(lb.getId())
                .employeeId(lb.getEmployeeId())
                .leaveTypeId(lb.getLeaveTypeId())
                .year(lb.getYear())
                .totalDays(lb.getTotalDays())
                .usedDays(lb.getUsedDays())
                .pendingDays(lb.getPendingDays())
                .build();
    }
}
