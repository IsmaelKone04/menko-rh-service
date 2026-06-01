package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.LeaveTypeNotFoundException;
import com.menko.rh.domain.model.LeaveType;
import com.menko.rh.domain.port.in.LeaveTypeUseCase;
import com.menko.rh.domain.port.out.LeaveTypeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveTypeUseCaseImpl implements LeaveTypeUseCase {

    private final LeaveTypeRepositoryPort leaveTypeRepository;

    @Override
    @Transactional
    public LeaveType create(CreateLeaveTypeCommand command) {
        if (leaveTypeRepository.existsByCode(command.code())) {
            throw new IllegalArgumentException("Un type de congé existe déjà avec le code : " + command.code());
        }

        LeaveType leaveType = LeaveType.builder()
                .id(UUID.randomUUID())
                .code(command.code().toUpperCase())
                .label(command.label())
                .paid(command.paid())
                .requiresMedicalCertificate(command.requiresMedicalCertificate())
                .maxDaysPerYear(command.maxDaysPerYear())
                .defaultDays(command.defaultDays())
                .active(true)
                .build();

        LeaveType saved = leaveTypeRepository.save(leaveType);
        log.info("Type de congé créé : code={}, paid={}", saved.getCode(), saved.isPaid());
        return saved;
    }

    @Override
    @Transactional
    public LeaveType update(UpdateLeaveTypeCommand command) {
        LeaveType existing = leaveTypeRepository.findById(command.id())
                .orElseThrow(() -> new LeaveTypeNotFoundException(command.id()));

        LeaveType updated = existing.toBuilder()
                .label(command.label())
                .paid(command.paid())
                .requiresMedicalCertificate(command.requiresMedicalCertificate())
                .maxDaysPerYear(command.maxDaysPerYear())
                .defaultDays(command.defaultDays())
                .active(command.active())
                .build();

        return leaveTypeRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveType getById(UUID id) {
        return leaveTypeRepository.findById(id)
                .orElseThrow(() -> new LeaveTypeNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveType getByCode(String code) {
        return leaveTypeRepository.findByCode(code)
                .orElseThrow(() -> new LeaveTypeNotFoundException(code));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveType> listAll(boolean activeOnly) {
        return leaveTypeRepository.findAll(activeOnly);
    }
}
