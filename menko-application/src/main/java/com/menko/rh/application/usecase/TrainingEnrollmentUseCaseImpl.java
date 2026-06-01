package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EnrollmentAlreadyExistsException;
import com.menko.rh.domain.exception.InvalidEvaluationStatusException;
import com.menko.rh.domain.exception.TrainingEnrollmentNotFoundException;
import com.menko.rh.domain.exception.TrainingSessionFullException;
import com.menko.rh.domain.exception.TrainingSessionNotFoundException;
import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.domain.model.TrainingEnrollment;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.port.in.TrainingEnrollmentUseCase;
import com.menko.rh.domain.port.out.TrainingEnrollmentRepositoryPort;
import com.menko.rh.domain.port.out.TrainingSessionRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingEnrollmentUseCaseImpl implements TrainingEnrollmentUseCase {

    private final TrainingEnrollmentRepositoryPort enrollmentRepository;
    private final TrainingSessionRepositoryPort    sessionRepository;

    @Override
    @Transactional
    public TrainingEnrollment enroll(UUID filialeId, EnrollCommand command) {
        var session = sessionRepository.findByIdAndCatalogFilialeId(command.sessionId(), filialeId)
                .orElseThrow(() -> new TrainingSessionNotFoundException(command.sessionId()));

        if (session.getStatus() == TrainingSessionStatus.CANCELLED
                || session.getStatus() == TrainingSessionStatus.COMPLETED) {
            throw new InvalidEvaluationStatusException(session.getStatus().name(), "PLANNED/IN_PROGRESS");
        }

        if (enrollmentRepository.existsBySessionIdAndEmployeeId(command.sessionId(), command.employeeId())) {
            throw new EnrollmentAlreadyExistsException(command.employeeId(), command.sessionId());
        }

        int currentCount = sessionRepository.countEnrollments(command.sessionId());
        if (currentCount >= session.getMaxParticipants()) {
            throw new TrainingSessionFullException(command.sessionId());
        }

        LocalDateTime now = LocalDateTime.now();
        TrainingEnrollment enrollment = enrollmentRepository.save(TrainingEnrollment.builder()
                .id(UUID.randomUUID())
                .sessionId(command.sessionId())
                .employeeId(command.employeeId())
                .status(EnrollmentStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Inscription formation créée : id={}, sessionId={}, employeeId={}",
                enrollment.getId(), command.sessionId(), command.employeeId());
        return enrollment;
    }

    @Override
    @Transactional
    public TrainingEnrollment completeEnrollment(UUID id, UUID filialeId, CompleteEnrollmentCommand command) {
        TrainingEnrollment enrollment = findInFiliale(id, filialeId);
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED
                || enrollment.getStatus() == EnrollmentStatus.ABSENT) {
            throw new InvalidEvaluationStatusException(enrollment.getStatus().name(), "PENDING/CONFIRMED");
        }
        return enrollmentRepository.save(enrollment.toBuilder()
                .status(EnrollmentStatus.COMPLETED)
                .completionDate(command.completionDate())
                .score(command.score())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public TrainingEnrollment cancelEnrollment(UUID id, UUID filialeId, UUID cancelledBy) {
        TrainingEnrollment enrollment = findInFiliale(id, filialeId);
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED
                || enrollment.getStatus() == EnrollmentStatus.ABSENT) {
            throw new InvalidEvaluationStatusException(enrollment.getStatus().name(), "PENDING/CONFIRMED");
        }
        log.info("Inscription {} annulée par {}", id, cancelledBy);
        return enrollmentRepository.save(enrollment.toBuilder()
                .status(EnrollmentStatus.ABSENT)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingEnrollment getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingEnrollment> listByEmployee(UUID employeeId, UUID filialeId,
                                                          EnrollmentStatus status, int page, int size) {
        return enrollmentRepository.findByEmployee(employeeId, filialeId, status, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TrainingEnrollment> listBySession(UUID sessionId, UUID filialeId,
                                                         int page, int size) {
        sessionRepository.findByIdAndCatalogFilialeId(sessionId, filialeId)
                .orElseThrow(() -> new TrainingSessionNotFoundException(sessionId));
        return enrollmentRepository.findBySession(sessionId, page, size);
    }

    private TrainingEnrollment findInFiliale(UUID id, UUID filialeId) {
        TrainingEnrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new TrainingEnrollmentNotFoundException(id));
        // Vérification isolation filiale via la session associée
        sessionRepository.findByIdAndCatalogFilialeId(enrollment.getSessionId(), filialeId)
                .orElseThrow(() -> new TrainingEnrollmentNotFoundException(id));
        return enrollment;
    }
}
