package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectLeaveRequestRequest(

        @NotBlank(message = "Le motif de refus est obligatoire")
        @Size(max = 500)
        String comment
) {}
