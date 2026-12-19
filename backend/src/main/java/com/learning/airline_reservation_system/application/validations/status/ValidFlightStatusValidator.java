package com.learning.airline_reservation_system.application.validations.status;

import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class ValidFlightStatusValidator implements ConstraintValidator<ValidFlightStatus, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) {
            return false;
        }

        return Arrays.stream(FlightStatus.values())
                .anyMatch(status -> status.toString().equalsIgnoreCase(value));
    }
}
