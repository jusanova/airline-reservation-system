package com.learning.airline_reservation_system.persistence.dtos.flight;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlightSearchItemDTO(
        Long id,
        String flightNumber,
        String originAirportCode,
        String destinationAirportCode,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        String airlineCode,
        String airlineName,
        BigDecimal price,
        boolean direct,
        Integer availableSeats
) {}
