package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.DisciplinaryAttachment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisciplinaryAttachmentRepositoryPort {

    DisciplinaryAttachment save(DisciplinaryAttachment attachment);

    Optional<DisciplinaryAttachment> findById(UUID id);

    List<DisciplinaryAttachment> findByRecordId(UUID recordId);

    void deleteById(UUID id);

    void deleteByRecordId(UUID recordId);
}
