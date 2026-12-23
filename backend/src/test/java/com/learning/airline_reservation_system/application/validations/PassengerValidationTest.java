package com.learning.airline_reservation_system.application.validations;

import com.learning.airline_reservation_system.application.validations.name.ValidNameValidator;
import com.learning.airline_reservation_system.application.validations.passport.ValidPassportValidator;
import com.learning.airline_reservation_system.persistence.dtos.passenger.CreatePassengerRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PassengerValidationTest {

    private final ValidNameValidator nameValidator = new ValidNameValidator();
    private final ValidPassportValidator passportValidator = new ValidPassportValidator();

    @ParameterizedTest
    @ValueSource(strings = {"Jānis", "Bērziņš", "Anna-Marie", "O'Brien", "Van Dijk", "Zoë", "Анна"})
    void acceptsNamesInAnyAlphabet(String name) {
        assertTrue(nameValidator.isValid(name, null), name);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "John3", "-Anna", "Anna-", "Anna  Lee", "<script>"})
    void rejectsInvalidNames(String name) {
        assertFalse(nameValidator.isValid(name, null), name);
    }

    @Test
    void requestNormalisesPassportAndTrimsNames() {
        CreatePassengerRequest request = new CreatePassengerRequest(
                "  Jānis ", " Bērziņš", LocalDate.of(1990, 1, 1), "MALE",
                1L, " lv12345ab ", LocalDate.now().plusYears(5)
        );

        assertEquals("Jānis", request.firstname());
        assertEquals("Bērziņš", request.lastname());
        assertEquals("LV12345AB", request.passportNumber());
        assertTrue(passportValidator.isValid(request.passportNumber(), null));
    }
}
