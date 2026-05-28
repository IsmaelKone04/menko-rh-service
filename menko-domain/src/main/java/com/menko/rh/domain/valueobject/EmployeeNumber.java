package com.menko.rh.domain.valueobject;

import java.util.Objects;

public record EmployeeNumber(String value) {

    public EmployeeNumber {
        Objects.requireNonNull(value, "Le matricule ne peut pas être null");
        if (value.isBlank()) throw new IllegalArgumentException("Le matricule ne peut pas être vide");
        if (value.length() > 50) throw new IllegalArgumentException("Le matricule ne peut pas dépasser 50 caractères");
    }

    @Override
    public String toString() {
        return value;
    }
}
