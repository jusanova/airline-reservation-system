package com.learning.airline_reservation_system.persistence.dtos.aircraft;

public record AircraftDTO(
        Long id,
        String model,
        String manufacturer,
        Integer capacity
) {
}
