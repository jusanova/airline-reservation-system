package com.learning.airline_reservation_system.application.services.route;

import com.learning.airline_reservation_system.persistence.entities.route.Route;

import java.util.List;

public interface RouteSearchService {

    List<Route> search(String originAirportCode, String destinationAirportCode);
}
