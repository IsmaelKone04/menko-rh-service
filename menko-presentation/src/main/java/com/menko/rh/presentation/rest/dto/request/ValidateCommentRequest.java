package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Size;

public record ValidateCommentRequest(
        @Size(max = 2000) String comment
) {}
