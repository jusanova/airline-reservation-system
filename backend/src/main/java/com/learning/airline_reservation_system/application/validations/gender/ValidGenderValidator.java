package com.learning.airline_reservation_system.application.validations.gender;

import com.learning.airline_reservation_system.persistence.entities.passenger.Gender;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
public class ValidGenderValidator implements ConstraintValidator<ValidGender, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) {
            return false;
        }

        return Arrays.stream(Gender.values())
                .anyMatch(gender -> gender.toString().equalsIgnoreCase(value));
    }
}
