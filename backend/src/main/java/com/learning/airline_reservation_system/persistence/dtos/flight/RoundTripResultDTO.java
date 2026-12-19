package com.learning.airline_reservation_system.persistence.dtos.flight;

import java.util.List;

public record RoundTripResultDTO (
        List<FlightSearchItemDTO> outbound,
        List<FlightSearchItemDTO> inbound
) {
}
