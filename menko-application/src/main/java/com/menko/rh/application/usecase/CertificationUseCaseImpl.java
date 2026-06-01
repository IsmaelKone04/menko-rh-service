package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.CertificationNotFoundException;
import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.port.in.CertificationUseCase;
import com.menko.rh.domain.port.out.CertificationRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificationUseCaseImpl implements CertificationUseCase {

    private final CertificationRepositoryPort certificationRepository;

    @Override
    @Transactional
    public Certification addCertification(UUID filialeId, AddCertificationCommand command) {
        LocalDateTime now = LocalDateTime.now();
        Certification certification = certificationRepository.save(Certification.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .name(command.name())
                .issuer(command.issuer())
                .obtainedDate(command.obtainedDate())
                .expiryDate(command.expiryDate())
                .sessionId(command.sessionId())
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Certification ajoutée : id={}, employeeId={}, name={}", certification.getId(), command.employeeId(), command.name());
        return certification;
    }

    @Override
    @Transactional
    public Certification updateCertification(UUID id, UUID filialeId, UpdateCertificationCommand command) {
        Certification certification = findInFiliale(id, filialeId);
        return certificationRepository.save(certification.toBuilder()
                .name(command.name())
                .issuer(command.issuer())
                .obtainedDate(command.obtainedDate())
                .expiryDate(command.expiryDate())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Certification getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Certification> listByEmployee(UUID employeeId, UUID filialeId, int page, int size) {
        return certificationRepository.findByEmployee(employeeId, filialeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Certification> listExpiringBefore(UUID filialeId, LocalDate before) {
        return certificationRepository.findExpiringBefore(filialeId, before);
    }

    private Certification findInFiliale(UUID id, UUID filialeId) {
        return certificationRepository.findByIdAndEmployeeFilialeId(id, filialeId)
                .orElseThrow(() -> new CertificationNotFoundException(id));
    }
}
