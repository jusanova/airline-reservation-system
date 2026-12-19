package com.learning.airline_reservation_system.persistence.dtos.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateBookingItemRequest(

        @NotNull(message = "Flight ID is required.")
        @Positive(message = "Flight ID must be positive.")
        Long flightId,

        @NotNull(message = "Passenger ID is required.")
        @Positive(message = "Passenger ID must be positive.")
        Long passengerId,

        @NotNull(message = "Currency is required.")
        String currency
) {
}
