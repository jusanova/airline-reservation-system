package com.learning.airline_reservation_system.application.services.airline;

import com.learning.airline_reservation_system.persistence.entities.airline.Airline;

import java.util.List;

public interface AirlineSearchService {
    List<Airline> search(String name, String iata, String icao, Long countryId);
}
