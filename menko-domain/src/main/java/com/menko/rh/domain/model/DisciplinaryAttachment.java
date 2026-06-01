package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class DisciplinaryAttachment {

    private final UUID          id;
    private final UUID          recordId;
    private final String        fileName;
    private final String        filePath;
    private final long          fileSize;
    private final String        fileType;
    private final UUID          uploadedBy;
    private final LocalDateTime uploadedAt;
}
