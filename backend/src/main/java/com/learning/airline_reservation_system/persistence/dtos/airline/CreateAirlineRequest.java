package com.learning.airline_reservation_system.persistence.dtos.airline;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateAirlineRequest(

        @NotBlank(message = "Name is required.")
        String name,

        String alias,

        @NotBlank(message = "IATA code is required.")
        @Uppercase(message = "IATA code must be uppercase.")
        @Size(min = 2, max = 2, message = "IATA code must be exactly 2 characters long.")
        String iata,

        @NotBlank(message = "ICAO code is required.")
        @Uppercase(message = "ICAO code must be uppercase.")
        @Size(min = 3, max = 3, message = "ICAO code must be exactly 3 characters long.")
        String icao,

        String callsign,

        String contactInfo,

        @NotNull(message = "Country ID is required.")
        @Positive(message = "Country ID must be positive.")
        Long countryId
) {
}
