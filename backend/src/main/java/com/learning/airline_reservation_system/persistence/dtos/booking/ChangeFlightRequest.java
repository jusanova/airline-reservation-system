package com.learning.airline_reservation_system.persistence.dtos.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeFlightRequest(

        @NotNull(message = "Flight ID is required.")
        @Positive(message = "Flight ID must be positive.")
        Long flightId
) {
}
