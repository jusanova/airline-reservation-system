package com.learning.airline_reservation_system.persistence.dtos.airport;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeAirportCityRequest(

        @NotNull(message = "City ID is required.")
        @Positive(message = "City ID must be positive.")
        Long cityId
) {
}
