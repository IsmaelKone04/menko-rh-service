package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByFilialeId(UUID filialeId, String search, int page, int size);

    long countByFilialeId(UUID filialeId, String search);

    List<User> findAll(String search, int page, int size);

    long countAll(String search);
}
