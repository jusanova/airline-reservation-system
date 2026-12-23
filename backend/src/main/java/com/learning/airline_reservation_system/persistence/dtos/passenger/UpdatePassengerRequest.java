package com.learning.airline_reservation_system.persistence.dtos.passenger;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.learning.airline_reservation_system.application.validations.gender.ValidGender;
import com.learning.airline_reservation_system.application.validations.name.ValidName;
import com.learning.airline_reservation_system.application.validations.passport.ValidPassport;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdatePassengerRequest(

        @ValidName(message = "First name may contain only letters, spaces, hyphens and apostrophes.")
        String firstname,

        @ValidName(message = "Last name may contain only letters, spaces, hyphens and apostrophes.")
        String lastname,

        @PastOrPresent(message = "Birth date cannot exceed the current date.")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dateOfBirth,

        @ValidGender(message = "Valid gender is required.")
        String gender,

        @NotNull(message = "Country ID is required.")
        @Positive(message = "Country ID must be positive.")
        Long countryId,

        @ValidPassport(message = "Passport number must be 6-9 letters or digits.")
        String passportNumber,

        @FutureOrPresent
        @JsonFormat(pattern = "dd/MM/yyyy")
        @NotNull(message = "Document expiry date is required.")
        LocalDate documentExpDate
) {
    public UpdatePassengerRequest {
        firstname = firstname == null ? null : firstname.strip();
        lastname = lastname == null ? null : lastname.strip();
        passportNumber = passportNumber == null ? null : passportNumber.strip().toUpperCase();
    }
}
