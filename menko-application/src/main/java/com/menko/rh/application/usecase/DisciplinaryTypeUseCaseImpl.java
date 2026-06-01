package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DisciplinaryTypeNotFoundException;
import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.model.DisciplinaryType;
import com.menko.rh.domain.port.in.DisciplinaryTypeUseCase;
import com.menko.rh.domain.port.out.DisciplinaryTypeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisciplinaryTypeUseCaseImpl implements DisciplinaryTypeUseCase {

    private final DisciplinaryTypeRepositoryPort typeRepository;

    @Override
    @Transactional
    public DisciplinaryType createType(CreateTypeCommand command) {
        DisciplinaryType type = typeRepository.save(DisciplinaryType.builder()
                .id(UUID.randomUUID())
                .name(command.name())
                .code(command.code())
                .description(command.description())
                .legalDelayDays(command.legalDelayDays())
                .active(true)
                .build());
        log.info("Type disciplinaire créé : id={}, name={}, code={}", type.getId(), command.name(), command.code());
        return type;
    }

    @Override
    @Transactional
    public DisciplinaryType updateType(UUID id, UpdateTypeCommand command) {
        DisciplinaryType type = typeRepository.findById(id)
                .orElseThrow(() -> new DisciplinaryTypeNotFoundException(id));
        return typeRepository.save(type.toBuilder()
                .name(command.name())
                .description(command.description())
                .legalDelayDays(command.legalDelayDays())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public DisciplinaryType getById(UUID id) {
        return typeRepository.findById(id)
                .orElseThrow(() -> new DisciplinaryTypeNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisciplinaryType> listAll() {
        return typeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisciplinaryType> listBySanctionCode(DisciplinarySanctionCode code) {
        return typeRepository.findBySanctionCode(code);
    }

    @Override
    @Transactional
    public void deactivateType(UUID id) {
        DisciplinaryType type = typeRepository.findById(id)
                .orElseThrow(() -> new DisciplinaryTypeNotFoundException(id));
        typeRepository.save(type.toBuilder().active(false).build());
        log.info("Type disciplinaire désactivé : id={}", id);
    }
}
