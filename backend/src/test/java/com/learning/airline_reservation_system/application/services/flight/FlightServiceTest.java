package com.learning.airline_reservation_system.application.services.flight;

import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.flight.FlightMapper;
import com.learning.airline_reservation_system.application.services.flight.events.publishers.FlightEventPublisher;
import com.learning.airline_reservation_system.persistence.dtos.flight.CreateFlightRequest;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.UpdateFlightRequest;
import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import com.learning.airline_reservation_system.persistence.entities.route.Route;
import com.learning.airline_reservation_system.persistence.repositories.AircraftRepository;
import com.learning.airline_reservation_system.persistence.repositories.AirlineRepository;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import com.learning.airline_reservation_system.persistence.repositories.RouteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    FlightRepository flightRepository;

    @Mock
    RouteRepository routeRepository;

    @Mock
    AirlineRepository airlineRepository;

    @Mock
    AircraftRepository aircraftRepository;

    @Mock
    FlightMapper mapper;

    @Mock
    FlightEventPublisher eventPublisher;

    @InjectMocks
    FlightService flightService;

    private Flight flight;
    private Route route;
    private Airline airline;
    private Aircraft aircraft;

    @BeforeEach
    void setup() {
        flight = mock(Flight.class);
        route = new Route();
        airline = new Airline();
        aircraft = new Aircraft();
    }


    @Test
    void getFlightById_success() {
        FlightDTO dto = mock(FlightDTO.class);

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));
        when(mapper.toDto(flight))
                .thenReturn(dto);

        FlightDTO result = flightService.getFlightById(1L);

        assertNotNull(result);
        verify(flightRepository).findById(1L);
        verify(mapper).toDto(flight);
    }

    @Test
    void getFlightById_notFound() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> flightService.getFlightById(1L)
        );
    }


    @Test
    void createFlight_success() {
        CreateFlightRequest request = mock(CreateFlightRequest.class);

        when(request.routeId()).thenReturn(10L);
        when(request.airlineId()).thenReturn(20L);
        when(request.aircraftId()).thenReturn(30L);
        when(request.arrivalTime()).thenReturn(LocalDateTime.now().plusHours(2));

        when(routeRepository.findById(10L))
                .thenReturn(Optional.of(route));
        when(airlineRepository.findById(20L))
                .thenReturn(Optional.of(airline));
        when(aircraftRepository.findById(30L))
                .thenReturn(Optional.of(aircraft));

        when(mapper.createFlight(request))
                .thenReturn(flight);
        when(flight.getDepartureTime())
                .thenReturn(LocalDateTime.now());

        when(flightRepository.save(flight))
                .thenReturn(flight);
        when(mapper.toDto(flight))
                .thenReturn(mock(FlightDTO.class));

        FlightDTO result = flightService.createFlight(request);

        assertNotNull(result);

        verify(flight).setRoute(route);
        verify(flight).setAirline(airline);
        verify(flight).setAircraft(aircraft);
        verify(flight).setStatus(FlightStatus.SCHEDULED);

        verify(eventPublisher).publishCreated(anyLong());
    }


    @Test
    void updateFlight_success() {
        UpdateFlightRequest request = mock(UpdateFlightRequest.class);

        when(request.routeId()).thenReturn(10L);
        when(request.airlineId()).thenReturn(20L);
        when(request.aircraftId()).thenReturn(30L);

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));
        when(routeRepository.findById(10L))
                .thenReturn(Optional.of(route));
        when(airlineRepository.findById(20L))
                .thenReturn(Optional.of(airline));
        when(aircraftRepository.findById(30L))
                .thenReturn(Optional.of(aircraft));

        when(flight.getDepartureTime())
                .thenReturn(LocalDateTime.now());
        when(flight.getArrivalTime())
                .thenReturn(LocalDateTime.now().plusHours(1));

        when(flightRepository.save(flight))
                .thenReturn(flight);
        when(mapper.toDto(flight))
                .thenReturn(mock(FlightDTO.class));

        FlightDTO result = flightService.updateFlight(request, 1L);

        assertNotNull(result);

        verify(mapper).updateFlight(request, flight);
        verify(eventPublisher).publishUpdated(anyLong());
    }

    @Test
    void deleteFlight_success() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        flightService.deleteFlight(1L);

        verify(flightRepository).delete(flight);
        verify(eventPublisher).publishDeleted(1L);
    }
}
