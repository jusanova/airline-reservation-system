package com.learning.airline_reservation_system.persistence.dtos.airline;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeAirlineCountryRequest(

        @NotNull(message = "Country ID is required.")
        @Positive(message = "Country ID must be positive.")
        Long countryId
) {
}
