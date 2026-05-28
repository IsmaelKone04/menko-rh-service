package com.menko.rh.domain.port.out;

import com.menko.rh.domain.valueobject.MatriculeSequence;

import java.util.UUID;

public interface MatriculeSequenceRepositoryPort {

    /**
     * Atomically increments the matricule counter for the given filiale and returns
     * the updated sequence (with the new currentValue). Uses a row-level lock
     * (SELECT FOR UPDATE) to prevent concurrent duplicates.
     */
    MatriculeSequence getAndIncrement(UUID filialeId);
}
