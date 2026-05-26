package com.menko.rh.domain.valueobject;

import java.util.UUID;

public record TokenFamily(UUID value) {

    public TokenFamily {
        if (value == null) {
            throw new IllegalArgumentException("Le family ID ne peut pas être null");
        }
    }

    public static TokenFamily newFamily() {
        return new TokenFamily(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
