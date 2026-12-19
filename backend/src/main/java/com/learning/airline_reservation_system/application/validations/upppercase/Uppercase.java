package com.learning.airline_reservation_system.application.validations.upppercase;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = UppercaseValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Uppercase {

    String message() default "learning.airline_reservation_system.validations.Uppercase.message}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}