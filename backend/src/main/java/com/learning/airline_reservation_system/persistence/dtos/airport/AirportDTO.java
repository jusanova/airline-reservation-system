package com.learning.airline_reservation_system.persistence.dtos.airport;

public record AirportDTO(
        Long id,
        String name,
        String iata,
        String icao,
        String country,
        String city
) {
}
