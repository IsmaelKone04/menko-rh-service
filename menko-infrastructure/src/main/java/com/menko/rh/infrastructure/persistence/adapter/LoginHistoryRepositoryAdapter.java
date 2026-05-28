package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.LoginHistory;
import com.menko.rh.domain.port.out.LoginHistoryRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.LoginHistoryJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.LoginHistoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LoginHistoryRepositoryAdapter implements LoginHistoryRepositoryPort {

    private final LoginHistoryJpaRepository jpaRepository;

    @Override
    public LoginHistory save(LoginHistory history) {
        return toDomain(jpaRepository.save(toEntity(history)));
    }

    @Override
    public List<LoginHistory> findByUserId(UUID userId, int page, int size) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long countByUserId(UUID userId) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(userId,
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
    }

    private LoginHistory toDomain(LoginHistoryJpaEntity e) {
        return LoginHistory.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .emailAttempted(e.getEmailAttempted())
                .success(e.isSuccess())
                .failureReason(e.getFailureReason())
                .ipAddress(e.getIpAddress())
                .userAgent(e.getUserAgent())
                .countryCode(e.getCountryCode())
                .city(e.getCity())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private LoginHistoryJpaEntity toEntity(LoginHistory h) {
        return LoginHistoryJpaEntity.builder()
                .id(h.getId())
                .userId(h.getUserId())
                .emailAttempted(h.getEmailAttempted())
                .success(h.isSuccess())
                .failureReason(h.getFailureReason())
                .ipAddress(h.getIpAddress())
                .userAgent(h.getUserAgent())
                .countryCode(h.getCountryCode())
                .city(h.getCity())
                .build();
    }
}
