package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class DocumentCategory {

    private final UUID    id;
    private final String  code;
    private final String  label;
    private final String  description;
    private final boolean requiresSensitiveRole;
    private final boolean active;
}
