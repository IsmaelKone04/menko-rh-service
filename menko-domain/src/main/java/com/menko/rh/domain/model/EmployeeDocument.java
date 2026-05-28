package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class EmployeeDocument {

    private final UUID          id;
    private final UUID          employeeId;
    private final UUID          categoryId;
    private final String        fileName;
    private final String        filePath;
    private final String        contentType;
    private final long          fileSize;
    private final int           version;
    private final boolean       isActive;
    private final String        description;
    private final UUID          uploadedBy;
    private final LocalDateTime uploadedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
