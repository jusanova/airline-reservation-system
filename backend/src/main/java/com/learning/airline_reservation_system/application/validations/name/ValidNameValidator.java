package com.learning.airline_reservation_system.application.validations.name;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidNameValidator  implements ConstraintValidator<ValidName, String> {


    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) {
            return false;
        }

        // Any alphabet incl. diacritics (Jānis Bērziņš), words joined by space, hyphen or apostrophe
        String nameRegex = "^\\p{L}+([ '’-]\\p{L}+)*$";
        return value.matches(nameRegex);
    }
}
