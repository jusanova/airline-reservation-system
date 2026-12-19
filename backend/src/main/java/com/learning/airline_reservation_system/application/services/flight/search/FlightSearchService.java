package com.learning.airline_reservation_system.application.services.flight.search;

import com.learning.airline_reservation_system.persistence.dtos.flight.FlightSearchResultDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.RoundTripResultDTO;

import java.time.LocalDate;

public interface FlightSearchService {

    RoundTripResultDTO searchRoundTrip(String origin, String destination, LocalDate depart, LocalDate ret);

    FlightSearchResultDTO searchOneWay(String origin, String destination, LocalDate depart);
}
