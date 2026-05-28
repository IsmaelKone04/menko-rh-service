package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.BankAccount;
import com.menko.rh.domain.port.out.BankAccountRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.BankAccountJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.BankAccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BankAccountRepositoryAdapter implements BankAccountRepositoryPort {

    private final BankAccountJpaRepository jpaRepository;

    @Override
    public BankAccount save(BankAccount bankAccount) {
        return toDomain(jpaRepository.save(toEntity(bankAccount)));
    }

    @Override
    public Optional<BankAccount> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<BankAccount> findByIdAndEmployeeId(UUID id, UUID employeeId) {
        return jpaRepository.findByIdAndEmployeeId(id, employeeId).map(this::toDomain);
    }

    @Override
    public List<BankAccount> findByEmployeeId(UUID employeeId) {
        return jpaRepository.findByEmployeeId(employeeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<BankAccount> findByEmployeeIdAndActive(UUID employeeId, boolean active) {
        return jpaRepository.findByEmployeeIdAndActive(employeeId, active).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<BankAccount> findPrimaryByEmployeeId(UUID employeeId) {
        return jpaRepository.findByEmployeeIdAndPrimaryTrue(employeeId).map(this::toDomain);
    }

    @Override
    @Transactional
    public void clearPrimaryForEmployee(UUID employeeId) {
        jpaRepository.clearPrimaryForEmployee(employeeId);
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private BankAccount toDomain(BankAccountJpaEntity e) {
        return BankAccount.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .bankName(e.getBankName())
                .accountHolderName(e.getAccountHolderName())
                .accountNumber(e.getAccountNumber())
                .iban(e.getIban())
                .swiftCode(e.getSwiftCode())
                .bankBranch(e.getBankBranch())
                .primary(e.isPrimary())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }

    private BankAccountJpaEntity toEntity(BankAccount b) {
        return BankAccountJpaEntity.builder()
                .id(b.getId())
                .employeeId(b.getEmployeeId())
                .bankName(b.getBankName())
                .accountHolderName(b.getAccountHolderName())
                .accountNumber(b.getAccountNumber())
                .iban(b.getIban())
                .swiftCode(b.getSwiftCode())
                .bankBranch(b.getBankBranch())
                .primary(b.isPrimary())
                .active(b.isActive())
                .createdBy(b.getCreatedBy())
                .updatedBy(b.getUpdatedBy())
                .build();
    }
}
