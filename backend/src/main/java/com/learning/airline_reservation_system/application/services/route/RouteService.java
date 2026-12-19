package com.learning.airline_reservation_system.application.services.route;

import com.learning.airline_reservation_system.persistence.dtos.route.CreateRouteRequest;
import com.learning.airline_reservation_system.persistence.dtos.route.RouteDTO;
import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import com.learning.airline_reservation_system.persistence.entities.route.Route;
import com.learning.airline_reservation_system.persistence.repositories.AirportRepository;
import com.learning.airline_reservation_system.persistence.repositories.RouteRepository;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.exceptions.SameOriginAndDestinationException;
import com.learning.airline_reservation_system.application.mappers.RouteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final static String ROUTE_NOT_FOUND = "Route not found";
    private static final String AIRPORT_NOT_FOUND = "Airport not found";

    private final RouteRepository routeRepository;
    private final AirportRepository airportRepository;

    private final RouteSearchServiceImpl searchService;
    private final RouteMapper mapper;

    public RouteDTO getRouteById(Long id) {
        Route route = routeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ROUTE_NOT_FOUND));
        return mapper.toDto(route);
    }

    public List<RouteDTO> search(String originAirportCode, String destinationAirportCode) {
        return searchService.search(originAirportCode, destinationAirportCode).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public RouteDTO createRoute(CreateRouteRequest request) {
        if (request.originAirportId().equals(request.destinationAirportId())) {
            throw new SameOriginAndDestinationException("Origin and destination airports must be different");
        }

        if (routeRepository.existsByOriginAndDestination(request.originAirportId(),
                request.destinationAirportId())) {
            throw new ResourceAlreadyExists("Route already exists");
        }

        Airport origin = fetchAirport(request.originAirportId());
        Airport destination = fetchAirport(request.destinationAirportId());

        Route route = mapper.createEntity(request);
        route.setOrigin(origin);
        route.setDestination(destination);
        route.setRouteCode(origin.getIata().concat(destination.getIata()));

        return mapper.toDto(routeRepository.save(route));
    }

    @Transactional
    public void deleteRoute(Long id) {
        if (!routeRepository.existsById(id)) {
            throw new ResourceNotFoundException(ROUTE_NOT_FOUND);
        }
        routeRepository.deleteById(id);
    }

    private Airport fetchAirport(Long id) {
        return airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRPORT_NOT_FOUND));
    }
}
