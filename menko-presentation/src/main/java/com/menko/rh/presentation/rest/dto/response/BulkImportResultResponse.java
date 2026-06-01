package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class BulkImportResultResponse {
    private final int created;
    private final int updated;
    private final int skipped;
    private final List<String> errors;
}
