package com.learning.airline_reservation_system.persistence.dtos.booking;

import java.math.BigDecimal;
import java.util.UUID;

public record BookingItemDTO(
        UUID bookingId,
        String flightNumber,
        String firstname,
        String lastname,
        String ticketNumber,
        BigDecimal price,
        String currency
) {
}