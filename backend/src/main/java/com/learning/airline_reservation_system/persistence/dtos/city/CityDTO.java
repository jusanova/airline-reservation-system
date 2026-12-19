package com.learning.airline_reservation_system.persistence.dtos.city;

public record CityDTO(
        Long id,
        String name,
        String code,
        Long countryId,
        Long timezoneId
) {}

