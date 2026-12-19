package com.learning.airline_reservation_system.application.validations.name;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidNameValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidName {
    String message() default "learning.airline_reservation_system.validations.ValidName.message}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
