package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DisciplinaryAttachmentNotFoundException;
import com.menko.rh.domain.exception.DisciplinaryRecordNotFoundException;
import com.menko.rh.domain.exception.DisciplinaryTypeNotFoundException;
import com.menko.rh.domain.exception.InvalidDisciplinaryStatusException;
import com.menko.rh.domain.model.DisciplinaryAttachment;
import com.menko.rh.domain.model.DisciplinaryRecord;
import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import com.menko.rh.domain.port.in.DisciplinaryRecordUseCase;
import com.menko.rh.domain.port.out.DisciplinaryAttachmentRepositoryPort;
import com.menko.rh.domain.port.out.DisciplinaryRecordRepositoryPort;
import com.menko.rh.domain.port.out.DisciplinaryTypeRepositoryPort;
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
public class DisciplinaryRecordUseCaseImpl implements DisciplinaryRecordUseCase {

    private final DisciplinaryRecordRepositoryPort     recordRepository;
    private final DisciplinaryTypeRepositoryPort       typeRepository;
    private final DisciplinaryAttachmentRepositoryPort attachmentRepository;

    @Override
    @Transactional
    public DisciplinaryRecord createRecord(CreateRecordCommand command) {
        typeRepository.findById(command.typeId())
                .orElseThrow(() -> new DisciplinaryTypeNotFoundException(command.typeId()));

        LocalDateTime now = LocalDateTime.now();
        DisciplinaryRecord record = recordRepository.save(DisciplinaryRecord.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .typeId(command.typeId())
                .description(command.description())
                .incidentDate(command.incidentDate())
                .status(DisciplinaryRecordStatus.DRAFT)
                .createdBy(command.createdBy())
                .attachments(List.of())
                .createdAt(now)
                .updatedAt(now)
                .build());
        log.info("Dossier disciplinaire créé : id={}, employeeId={}", record.getId(), command.employeeId());
        return record;
    }

    @Override
    @Transactional(readOnly = true)
    public DisciplinaryRecord getById(UUID id, UUID filialeId) {
        return findInFiliale(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DisciplinaryRecord> listByFiliale(UUID filialeId, RecordFilter filter, int page, int size) {
        return recordRepository.findByFiliale(
                filialeId,
                filter.employeeId(),
                filter.sanctionCode(),
                filter.status(),
                filter.from(),
                filter.to(),
                page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DisciplinaryRecord> listByEmployee(UUID employeeId, UUID filialeId,
                                                          RecordFilter filter, int page, int size) {
        return recordRepository.findByEmployee(
                employeeId, filialeId,
                filter.sanctionCode(),
                filter.status(),
                filter.from(),
                filter.to(),
                page, size);
    }

    @Override
    @Transactional
    public DisciplinaryRecord notify(UUID id, UUID filialeId, LocalDate notificationDate) {
        DisciplinaryRecord record = findInFiliale(id, filialeId);
        if (record.getStatus() != DisciplinaryRecordStatus.DRAFT) {
            throw new InvalidDisciplinaryStatusException(
                    record.getStatus().name(), DisciplinaryRecordStatus.NOTIFIED.name());
        }
        return recordRepository.save(record.toBuilder()
                .status(DisciplinaryRecordStatus.NOTIFIED)
                .notificationDate(notificationDate)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public DisciplinaryRecord appeal(UUID id, UUID filialeId) {
        DisciplinaryRecord record = findInFiliale(id, filialeId);
        if (record.getStatus() != DisciplinaryRecordStatus.NOTIFIED) {
            throw new InvalidDisciplinaryStatusException(
                    record.getStatus().name(), DisciplinaryRecordStatus.APPEALED.name());
        }
        return recordRepository.save(record.toBuilder()
                .status(DisciplinaryRecordStatus.APPEALED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public DisciplinaryRecord validateByRH(UUID id, UUID filialeId, UUID rhId) {
        DisciplinaryRecord record = findInFiliale(id, filialeId);
        if (record.getStatus() == DisciplinaryRecordStatus.CLOSED) {
            throw new InvalidDisciplinaryStatusException(record.getStatus().name(), "DRAFT/NOTIFIED/APPEALED");
        }
        LocalDateTime now = LocalDateTime.now();
        return recordRepository.save(record.toBuilder()
                .rhValidatedBy(rhId)
                .rhValidatedAt(now)
                .updatedAt(now)
                .build());
    }

    @Override
    @Transactional
    public DisciplinaryRecord validateByDirection(UUID id, UUID filialeId, UUID directionId) {
        DisciplinaryRecord record = findInFiliale(id, filialeId);
        if (record.getStatus() == DisciplinaryRecordStatus.CLOSED) {
            throw new InvalidDisciplinaryStatusException(record.getStatus().name(), "DRAFT/NOTIFIED/APPEALED");
        }
        LocalDateTime now = LocalDateTime.now();
        return recordRepository.save(record.toBuilder()
                .directionValidatedBy(directionId)
                .directionValidatedAt(now)
                .updatedAt(now)
                .build());
    }

    @Override
    @Transactional
    public DisciplinaryRecord close(UUID id, UUID filialeId) {
        DisciplinaryRecord record = findInFiliale(id, filialeId);
        if (record.getStatus() == DisciplinaryRecordStatus.CLOSED) {
            throw new InvalidDisciplinaryStatusException(record.getStatus().name(), "DRAFT/NOTIFIED/APPEALED");
        }
        return recordRepository.save(record.toBuilder()
                .status(DisciplinaryRecordStatus.CLOSED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public DisciplinaryAttachment addAttachment(UUID recordId, UUID filialeId, AddAttachmentCommand command) {
        findInFiliale(recordId, filialeId);
        DisciplinaryAttachment attachment = attachmentRepository.save(DisciplinaryAttachment.builder()
                .id(UUID.randomUUID())
                .recordId(recordId)
                .fileName(command.fileName())
                .filePath(command.filePath())
                .fileSize(command.fileSize())
                .fileType(command.fileType())
                .uploadedBy(command.uploadedBy())
                .uploadedAt(LocalDateTime.now())
                .build());
        log.info("Pièce jointe ajoutée au dossier {} : fileName={}", recordId, command.fileName());
        return attachment;
    }

    @Override
    @Transactional
    public void removeAttachment(UUID recordId, UUID attachmentId, UUID filialeId) {
        findInFiliale(recordId, filialeId);
        attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new DisciplinaryAttachmentNotFoundException(attachmentId));
        attachmentRepository.deleteById(attachmentId);
        log.info("Pièce jointe {} supprimée du dossier {}", attachmentId, recordId);
    }

    private DisciplinaryRecord findInFiliale(UUID id, UUID filialeId) {
        return recordRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new DisciplinaryRecordNotFoundException(id));
    }
}
