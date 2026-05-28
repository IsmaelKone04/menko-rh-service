package com.menko.rh.presentation.rest.validation;

import com.menko.rh.domain.model.CareerChangeType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TerminationChangeTypeValidator implements ConstraintValidator<ValidTerminationChangeType, CareerChangeType> {

    @Override
    public boolean isValid(CareerChangeType value, ConstraintValidatorContext context) {
        if (value == null) return true; // @NotNull handles null separately
        return value == CareerChangeType.TERMINATION || value == CareerChangeType.RESIGNATION;
    }
}
