package com.learning.airline_reservation_system.persistence.dtos.flight;

import java.util.List;

public record FlightSearchResultDTO(
        List<FlightSearchItemDTO> flights
) {
}
