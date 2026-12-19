package com.learning.airline_reservation_system.persistence.dtos.timezone;

public record TimezoneDTO(
        Long id,
        String tzName,
        Short utcOffsetMinutes
) {
}
