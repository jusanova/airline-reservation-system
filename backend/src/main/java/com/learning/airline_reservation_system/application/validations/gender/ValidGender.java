package com.learning.airline_reservation_system.application.validations.gender;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidGenderValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGender {
    String message() default "learning.airline_reservation_system.validations.ValidGender.message}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
