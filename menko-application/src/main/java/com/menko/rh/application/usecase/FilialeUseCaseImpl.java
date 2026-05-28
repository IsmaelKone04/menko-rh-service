package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.FilialeNotFoundException;
import com.menko.rh.domain.model.Filiale;
import com.menko.rh.domain.port.in.FilialeUseCase;
import com.menko.rh.domain.port.out.FilialeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilialeUseCaseImpl implements FilialeUseCase {

    private final FilialeRepositoryPort filialeRepository;

    @Override
    @Transactional
    public Filiale createFiliale(CreateFilialeCommand command) {
        Filiale filiale = Filiale.builder()
                .id(UUID.randomUUID())
                .code(command.code().toUpperCase())
                .nom(command.nom())
                .description(command.description())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return filialeRepository.save(filiale);
    }

    @Override
    @Transactional
    public Filiale updateFiliale(UpdateFilialeCommand command) {
        Filiale filiale = filialeRepository.findById(command.id())
                .orElseThrow(() -> new FilialeNotFoundException(command.id().toString()));

        filiale.update(command.nom(), command.description());
        return filialeRepository.save(filiale);
    }

    @Override
    @Transactional(readOnly = true)
    public Filiale getById(UUID id) {
        return filialeRepository.findById(id)
                .orElseThrow(() -> new FilialeNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Filiale> listAll() {
        return filialeRepository.findAll();
    }

    @Override
    @Transactional
    public void deactivate(UUID id) {
        Filiale filiale = filialeRepository.findById(id)
                .orElseThrow(() -> new FilialeNotFoundException(id.toString()));
        filiale.deactivate();
        filialeRepository.save(filiale);
    }
}
