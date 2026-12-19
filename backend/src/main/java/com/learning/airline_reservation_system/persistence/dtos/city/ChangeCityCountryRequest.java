package com.learning.airline_reservation_system.persistence.dtos.city;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeCityCountryRequest(

        @NotNull(message = "Country id is required.")
        @Positive(message = "Cuntry id must be positive.")
        Long countryId
) {
}
