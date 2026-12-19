package com.learning.airline_reservation_system.application.validations.name;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidNameValidator  implements ConstraintValidator<ValidName, String> {


    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) {
            return false;
        }

        String nameRegex = "^[A-Za-z]+([ '-][A-Za-z]+)*$";
        return value.matches(nameRegex);
    }
}
