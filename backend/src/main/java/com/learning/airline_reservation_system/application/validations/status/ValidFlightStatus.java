package com.learning.airline_reservation_system.application.validations.status;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidFlightStatusValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidFlightStatus {
    String message() default "learning.airline_reservation_system.validations.ValidFlight.message}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
