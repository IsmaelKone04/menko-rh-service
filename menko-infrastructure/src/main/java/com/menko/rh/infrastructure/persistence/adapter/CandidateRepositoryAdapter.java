package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.out.CandidateRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.CandidateJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.CandidateJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CandidateRepositoryAdapter implements CandidateRepository {

    private final CandidateJpaRepository jpaRepository;

    @Override
    public Candidate save(Candidate candidate) {
        return toDomain(jpaRepository.save(toEntity(candidate)));
    }

    @Override
    public Optional<Candidate> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Candidate> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public Optional<Candidate> findByEmailAndFilialeId(String email, UUID filialeId) {
        return jpaRepository.findByEmailAndFilialeId(email, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<Candidate> findByFilialeId(UUID filialeId, UUID jobPostingId, CandidateStatus status,
                                                   CandidateSource source, Boolean inTalentPool, String search,
                                                   int page, int size) {
        Page<CandidateJpaEntity> result = jpaRepository.findByFiliale(
                filialeId, jobPostingId, status, source, inTalentPool, search, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    private Candidate toDomain(CandidateJpaEntity e) {
        return Candidate.builder()
                .id(e.getId())
                .jobPostingId(e.getJobPostingId())
                .filialeId(e.getFilialeId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .cvPath(e.getCvPath())
                .source(e.getSource())
                .status(e.getStatus())
                .score(e.getScore())
                .notes(e.getNotes())
                .inTalentPool(e.isInTalentPool())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private CandidateJpaEntity toEntity(Candidate c) {
        return CandidateJpaEntity.builder()
                .id(c.getId())
                .jobPostingId(c.getJobPostingId())
                .filialeId(c.getFilialeId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .cvPath(c.getCvPath())
                .source(c.getSource())
                .status(c.getStatus())
                .score(c.getScore())
                .notes(c.getNotes())
                .inTalentPool(c.isInTalentPool())
                .build();
    }
}
