package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Filiale;

import java.util.List;
import java.util.UUID;

public interface FilialeUseCase {

    record CreateFilialeCommand(String code, String nom, String description) {}

    record UpdateFilialeCommand(UUID id, String nom, String description) {}

    Filiale createFiliale(CreateFilialeCommand command);

    Filiale updateFiliale(UpdateFilialeCommand command);

    Filiale getById(UUID id);

    List<Filiale> listAll();

    void deactivate(UUID id);
}
