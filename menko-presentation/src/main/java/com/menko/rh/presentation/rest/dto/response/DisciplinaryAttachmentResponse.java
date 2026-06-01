package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class DisciplinaryAttachmentResponse {
    private UUID id;
    private UUID recordId;
    private String fileName;
    private String filePath;
    private long fileSize;
    private String fileType;
    private UUID uploadedBy;
    private LocalDateTime uploadedAt;
}
