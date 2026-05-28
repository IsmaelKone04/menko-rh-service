package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.LoginHistory;

import java.util.List;
import java.util.UUID;

public interface LoginHistoryRepositoryPort {

    LoginHistory save(LoginHistory loginHistory);

    List<LoginHistory> findByUserId(UUID userId, int page, int size);

    long countByUserId(UUID userId);
}
