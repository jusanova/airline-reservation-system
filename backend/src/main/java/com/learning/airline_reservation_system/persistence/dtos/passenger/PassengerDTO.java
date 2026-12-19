package com.learning.airline_reservation_system.persistence.dtos.passenger;

import java.time.LocalDate;

public record PassengerDTO(
        Long id,
        String firstname,
        String lastname,
        LocalDate dateOfBirth,
        String gender,
        Long countryId
) {
}
