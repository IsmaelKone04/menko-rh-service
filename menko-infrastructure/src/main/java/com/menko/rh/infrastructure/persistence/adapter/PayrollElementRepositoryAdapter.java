package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.PayrollElement;
import com.menko.rh.domain.port.out.PayrollElementRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.PayrollElementJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.PayrollElementJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PayrollElementRepositoryAdapter implements PayrollElementRepositoryPort {

    private final PayrollElementJpaRepository jpaRepository;

    @Override
    public PayrollElement save(PayrollElement element) {
        UUID id = element.id() != null ? element.id() : UUID.randomUUID();
        PayrollElementJpaEntity entity = toEntity(element, id);
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<PayrollElement> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<PayrollElement> findByFilialeAndPeriod(UUID filialeId, int year, int month) {
        return jpaRepository.findByFilialeIdAndYearAndMonth(filialeId, year, month)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<PayrollElement> findByFilialeAndPeriodPaged(UUID filialeId, int year, int month, int page, int size) {
        return jpaRepository.findByFilialeIdAndYearAndMonth(filialeId, year, month,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent().stream().map(this::toDomain).toList();
    }

    @Override
    public long countByFilialeAndPeriod(UUID filialeId, int year, int month) {
        return jpaRepository.countByFilialeIdAndYearAndMonth(filialeId, year, month);
    }

    @Override
    public List<PayrollElement> findByEmployeeAndPeriod(UUID employeeId, int year, int month) {
        return jpaRepository.findByEmployeeIdAndYearAndMonth(employeeId, year, month)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    private PayrollElement toDomain(PayrollElementJpaEntity e) {
        return new PayrollElement(
                e.getId(),
                e.getEmployeeId(),
                e.getFilialeId(),
                e.getYear(),
                e.getMonth(),
                e.getElementType(),
                e.getLabel(),
                e.getAmount(),
                e.getDescription(),
                e.getCreatedBy(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    private PayrollElementJpaEntity toEntity(PayrollElement p, UUID id) {
        return PayrollElementJpaEntity.builder()
                .id(id)
                .employeeId(p.employeeId())
                .filialeId(p.filialeId())
                .year(p.year())
                .month(p.month())
                .elementType(p.elementType())
                .label(p.label())
                .amount(p.amount())
                .description(p.description())
                .createdBy(p.createdBy())
                .build();
    }
}
