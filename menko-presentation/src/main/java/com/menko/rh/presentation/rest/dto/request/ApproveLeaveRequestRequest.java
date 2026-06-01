package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.Size;

public record ApproveLeaveRequestRequest(

        @Size(max = 500)
        String comment
) {}
