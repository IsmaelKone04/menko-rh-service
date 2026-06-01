package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateObjectiveRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 1000) String description,
        LocalDate dueDate,
        int targetValue
) {}
