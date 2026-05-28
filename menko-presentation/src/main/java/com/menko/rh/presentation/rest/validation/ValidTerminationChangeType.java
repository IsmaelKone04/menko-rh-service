package com.menko.rh.presentation.rest.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TerminationChangeTypeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTerminationChangeType {
    String message() default "Le type doit être TERMINATION ou RESIGNATION";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
