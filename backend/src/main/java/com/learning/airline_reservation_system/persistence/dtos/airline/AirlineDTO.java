package com.learning.airline_reservation_system.persistence.dtos.airline;

public record AirlineDTO(
        Long id,
        String name,
        String alias,
        String iata,
        String icao,
        String callsign,
        String contactInfo,
        Long countryId
) {
}
