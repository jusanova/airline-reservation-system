package com.learning.airline_reservation_system.application.validations.passport;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidPassportValidator implements ConstraintValidator<ValidPassport, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) {
            return false;
        }

        String passportRegex = "^[A-Z0-9]{6,9}$";

        return value.matches(passportRegex);
    }
}
