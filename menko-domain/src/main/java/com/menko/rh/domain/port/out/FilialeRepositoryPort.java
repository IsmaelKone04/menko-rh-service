package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Filiale;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FilialeRepositoryPort {

    Filiale save(Filiale filiale);

    Optional<Filiale> findById(UUID id);

    Optional<Filiale> findByCode(String code);

    boolean existsByCode(String code);

    List<Filiale> findAll();

    List<Filiale> findAllActive();
}
