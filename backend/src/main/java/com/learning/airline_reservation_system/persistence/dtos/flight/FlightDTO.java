package com.learning.airline_reservation_system.persistence.dtos.flight;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlightDTO(
        Long id,
        String flightNumber,
        Long airlineId,
        Long routeId,
        Long aircraftId,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal price,
        int availableSeats,
        String status
) {
}
