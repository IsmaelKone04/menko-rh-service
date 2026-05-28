package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class DocumentCategoryResponse {
    private final UUID    id;
    private final String  code;
    private final String  label;
    private final String  description;
    private final boolean requiresSensitiveRole;
}
