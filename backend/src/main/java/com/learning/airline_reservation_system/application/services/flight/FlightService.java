package com.learning.airline_reservation_system.application.services.flight;

import com.learning.airline_reservation_system.persistence.dtos.flight.CreateFlightRequest;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.UpdateFlightRequest;
import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import com.learning.airline_reservation_system.persistence.entities.route.Route;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import com.learning.airline_reservation_system.persistence.repositories.AircraftRepository;
import com.learning.airline_reservation_system.persistence.repositories.AirlineRepository;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import com.learning.airline_reservation_system.persistence.repositories.RouteRepository;
import com.learning.airline_reservation_system.application.exceptions.InvalidDepartureArrivalTime;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.flight.FlightMapper;
import com.learning.airline_reservation_system.application.services.flight.events.publishers.FlightEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FlightService {

    private static final String FLIGHT_NOT_FOUND = "Flight not found";

    private final FlightRepository flightRepository;
    private final RouteRepository routeRepository;
    private final AirlineRepository airlineRepository;
    private final AircraftRepository aircraftRepository;

    private final FlightMapper mapper;
    private final FlightEventPublisher eventPublisher;

    public FlightDTO getFlightById(Long id) {
        return mapper.toDto(fetchFlight(id));
    }

    @Transactional
    public FlightDTO createFlight(CreateFlightRequest request) {
        Route route = fetchRoute(request.routeId());
        Airline airline = fetchAirline(request.airlineId());
        Aircraft aircraft = fetchAircraft(request.aircraftId());

        Flight flight = mapper.createFlight(request);

        validateTimes(flight.getDepartureTime(), request.arrivalTime());

        flight.setRoute(route);
        flight.setAirline(airline);
        flight.setAircraft(aircraft);
        flight.setStatus(FlightStatus.SCHEDULED);

        try {
            Flight saved = flightRepository.save(flight);

            eventPublisher.publishCreated(saved.getId());

            return mapper.toDto(saved);

        } catch (DataIntegrityViolationException e) {
            throw new ResourceAlreadyExists("Flight with same airline, number and departure already exists");
        }
    }

    @Transactional
    public FlightDTO updateFlight(UpdateFlightRequest request, Long id) {
        Flight flight = fetchFlight(id);
        Route route = fetchRoute(request.routeId());
        Airline airline = fetchAirline(request.airlineId());
        Aircraft aircraft = fetchAircraft(request.aircraftId());

        mapper.updateFlight(request, flight);

        validateTimes(flight.getDepartureTime(), flight.getArrivalTime());

        flight.setRoute(route);
        flight.setAirline(airline);
        flight.setAircraft(aircraft);

        try {
            Flight updated = flightRepository.save(flight);

            eventPublisher.publishUpdated(updated.getId());

            return mapper.toDto(updated);

        } catch (DataIntegrityViolationException e) {
            throw new ResourceAlreadyExists("Flight with same airline, number and departure already exists");
        }
    }

    @Transactional
    public void deleteFlight(Long id) {
        Flight flight = fetchFlight(id);
        flightRepository.delete(flight);
        eventPublisher.publishDeleted(id);
    }

    private void validateTimes(LocalDateTime departure, LocalDateTime arrival) {
        if (!departure.isBefore(arrival)) {
            throw new InvalidDepartureArrivalTime("Departure time must be before Arrival time");
        }
    }

    private Flight fetchFlight(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(FLIGHT_NOT_FOUND));
    }

    private Airline fetchAirline(Long id) {
        return airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found"));
    }

    private Route fetchRoute(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found"));
    }

    private Aircraft fetchAircraft(Long id) {
        return aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
    }
}
