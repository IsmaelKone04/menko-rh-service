package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddDisciplinaryAttachmentRequest(
        @NotBlank @Size(max = 255) String fileName,
        @NotBlank @Size(max = 500) String filePath,
        @Min(1) long fileSize,
        @NotBlank @Size(max = 100) String fileType
) {}
