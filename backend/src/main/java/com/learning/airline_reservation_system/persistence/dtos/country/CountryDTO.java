package com.learning.airline_reservation_system.persistence.dtos.country;

public record CountryDTO(
        Long id,
        String name,
        String code
) { }