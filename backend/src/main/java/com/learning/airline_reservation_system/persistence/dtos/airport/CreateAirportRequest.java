package com.learning.airline_reservation_system.persistence.dtos.airport;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateAirportRequest(

        @NotBlank(message = "Name is required.")
        String name,

        @NotBlank(message = "IATA code is required.")
        @Uppercase(message = "IATA code must be uppercase.")
        @Size(min = 3, max = 3, message = "IATA code must be exactly 3 characters long.")
        String iata,

        @NotBlank(message = "ICAO code is required.")
        @Uppercase(message = "ICAO code must be uppercase.")
        @Size(min = 4, max = 4, message = "ICAO code must be exactly 4 characters long.")
        String icao,

        @NotNull(message = "City ID is required.")
        @Positive(message = "City ID must be positive.")
        Long cityId
) {
}