package com.learning.airline_reservation_system.persistence.dtos.booking;

import jakarta.validation.constraints.NotNull;

public record UpdateBookingItemRequest(

        @NotNull(message = "Currency is required.")
        String currency
) {
}
