package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record NotifyDisciplinaryRecordRequest(
        @NotNull LocalDate notificationDate
) {}
