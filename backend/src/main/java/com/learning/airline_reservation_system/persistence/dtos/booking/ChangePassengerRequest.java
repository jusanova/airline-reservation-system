package com.learning.airline_reservation_system.persistence.dtos.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangePassengerRequest(

        @NotNull(message = "Passenger ID is required.")
        @Positive(message = "Passenger ID must be positive.")
        Long passengerId
) {
}
