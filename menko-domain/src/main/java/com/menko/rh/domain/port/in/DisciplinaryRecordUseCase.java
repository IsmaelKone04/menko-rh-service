package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.DisciplinaryAttachment;
import com.menko.rh.domain.model.DisciplinaryRecord;
import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.UUID;

public interface DisciplinaryRecordUseCase {

    record CreateRecordCommand(
            UUID employeeId,
            UUID filialeId,
            UUID typeId,
            String description,
            LocalDate incidentDate,
            UUID createdBy
    ) {}

    record AddAttachmentCommand(
            String fileName,
            String filePath,
            long fileSize,
            String fileType,
            UUID uploadedBy
    ) {}

    record RecordFilter(
            UUID employeeId,
            DisciplinarySanctionCode sanctionCode,
            DisciplinaryRecordStatus status,
            LocalDate from,
            LocalDate to
    ) {}

    DisciplinaryRecord createRecord(CreateRecordCommand command);

    DisciplinaryRecord getById(UUID id, UUID filialeId);

    PagedResult<DisciplinaryRecord> listByFiliale(UUID filialeId, RecordFilter filter, int page, int size);

    PagedResult<DisciplinaryRecord> listByEmployee(UUID employeeId, UUID filialeId, RecordFilter filter, int page, int size);

    DisciplinaryRecord notify(UUID id, UUID filialeId, LocalDate notificationDate);

    DisciplinaryRecord appeal(UUID id, UUID filialeId);

    DisciplinaryRecord validateByRH(UUID id, UUID filialeId, UUID rhId);

    DisciplinaryRecord validateByDirection(UUID id, UUID filialeId, UUID directionId);

    DisciplinaryRecord close(UUID id, UUID filialeId);

    DisciplinaryAttachment addAttachment(UUID recordId, UUID filialeId, AddAttachmentCommand command);

    void removeAttachment(UUID recordId, UUID attachmentId, UUID filialeId);
}
