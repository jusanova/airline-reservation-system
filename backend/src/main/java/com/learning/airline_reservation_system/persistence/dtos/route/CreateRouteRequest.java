package com.learning.airline_reservation_system.persistence.dtos.route;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateRouteRequest(

        @NotNull(message = "Origin airport ID is required.")
        @Positive(message = "Airport ID must be positive.")
        Long originAirportId,

        @NotNull(message = "Destination airport ID is required.")
        @Positive(message = "Airport ID must be positive.")
        Long destinationAirportId,

        @NotNull(message = "Stops quantity is required.")
        @PositiveOrZero(message = "Stops quantity must be positive.")
        Integer stops
) {
}
