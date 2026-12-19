package com.learning.airline_reservation_system.application.services.route;

import com.learning.airline_reservation_system.persistence.entities.route.Route;
import com.learning.airline_reservation_system.persistence.repositories.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteSearchServiceImpl implements RouteSearchService {

    private final RouteRepository repository;

    @Override
    public List<Route> search(String originAirportCode, String destinationAirportCode) {
        if (originAirportCode != null && destinationAirportCode != null) {
            return findRouteByOriginAndDestinationAirport(originAirportCode, destinationAirportCode);
        } else if (originAirportCode != null) {
            return findRouteByOriginAirport(originAirportCode);
        } else if (destinationAirportCode != null) {
            return findRouteByDestinationAirport(destinationAirportCode);
        }
        return List.of();
    }

    private List<Route> findRouteByOriginAndDestinationAirport(String originAirportIata, String destAirportIata) {
        return repository.findByOriginAndDestinationAirport(originAirportIata, destAirportIata);
    }

    private List<Route> findRouteByOriginAirport(String airportIata) {
        return repository.findByOriginAirport(airportIata);
    }

    private List<Route> findRouteByDestinationAirport(String airportIata) {
        return repository.findByDestinationAirport(airportIata);
    }
}
