package com.learning.airline_reservation_system.persistence.dtos.route;

import com.learning.airline_reservation_system.persistence.dtos.airport.AirportDTO;

public record RouteDTO(
        Long id,
        AirportDTO origin,
        AirportDTO destination,
        Integer stops
) {
}
