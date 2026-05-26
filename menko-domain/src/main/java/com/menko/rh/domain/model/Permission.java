package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Permission {

    private final UUID id;
    private final String code;
    private final String description;
    private final String module;
}
