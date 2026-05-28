package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.port.out.MatriculeSequenceRepositoryPort;
import com.menko.rh.domain.valueobject.MatriculeSequence;
import com.menko.rh.infrastructure.persistence.entity.EmployeeNumberSequenceJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.FilialeConfigJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EmployeeNumberSequenceJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.FilialeConfigJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MatriculeSequenceRepositoryAdapter implements MatriculeSequenceRepositoryPort {

    private static final String DEFAULT_PREFIX = "EMP";
    private static final String DEFAULT_FORMAT = "{PREFIX}-{YEAR}-{SEQ:4}";

    private final EmployeeNumberSequenceJpaRepository sequenceRepository;
    private final FilialeConfigJpaRepository configRepository;

    @Override
    @Transactional
    public MatriculeSequence getAndIncrement(UUID filialeId) {
        EmployeeNumberSequenceJpaEntity seq = sequenceRepository.findByFilialeIdWithLock(filialeId)
                .orElseGet(() -> sequenceRepository.save(
                        EmployeeNumberSequenceJpaEntity.builder()
                                .filialeId(filialeId)
                                .currentValue(0)
                                .build()
                ));

        int preIncrementValue = seq.getCurrentValue();
        seq.setCurrentValue(preIncrementValue + 1);
        sequenceRepository.save(seq);

        FilialeConfigJpaEntity config = configRepository.findByFilialeId(filialeId).orElse(null);
        String prefix = (config != null && config.getMatriculePrefix() != null)
                ? config.getMatriculePrefix()
                : DEFAULT_PREFIX;
        String format = (config != null && config.getMatriculeFormat() != null)
                ? config.getMatriculeFormat()
                : DEFAULT_FORMAT;

        return new MatriculeSequence(filialeId, prefix, format, preIncrementValue);
    }
}
