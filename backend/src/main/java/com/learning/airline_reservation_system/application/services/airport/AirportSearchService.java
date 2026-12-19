package com.learning.airline_reservation_system.application.services.airport;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;

import java.util.List;

public interface AirportSearchService {
    List<Airport> search(String name, String iata, String icao, Long cityId, Long countryId);
}
