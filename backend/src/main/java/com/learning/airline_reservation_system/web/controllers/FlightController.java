package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.application.services.flight.search.FlightSearchService;
import com.learning.airline_reservation_system.persistence.dtos.flight.*;
import com.learning.airline_reservation_system.persistence.dtos.flight.*;
import com.learning.airline_reservation_system.application.services.flight.FlightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService service;
    private final FlightSearchService searchService;

    @GetMapping("/{flightId}")
    public ResponseEntity<FlightDTO> getFlightById(@PathVariable Long flightId) {
        return ResponseEntity.ok(service.getFlightById(flightId));
    }

    @GetMapping("/available-dates")
    public ResponseEntity<List<LocalDate>> getAvailableDates(
            @RequestParam String origin,
            @RequestParam String destination
    ) {
        return ResponseEntity.ok(searchService.findAvailableDates(origin, destination));
    }

    @GetMapping("/transport/{origin}/{destination}/{departure}/{returnDate}")
    public ResponseEntity<RoundTripResultDTO> searchRoundTrip(
            @PathVariable String origin,
            @PathVariable String destination,
            @PathVariable LocalDate departure,
            @PathVariable LocalDate returnDate
    ) {
        return ResponseEntity.ok(searchService.searchRoundTrip(origin, destination, departure, returnDate));
    }

    @GetMapping("/transport/{origin}/{destination}/{departure}")
    public ResponseEntity<FlightSearchResultDTO> searchOneWay(
            @PathVariable String origin,
            @PathVariable String destination,
            @PathVariable LocalDate departure
    ) {
        return ResponseEntity.ok(searchService.searchOneWay(origin, destination, departure));
    }


    @PostMapping
    public ResponseEntity<FlightDTO> createFlight(
            @RequestBody @Valid CreateFlightRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        FlightDTO flightDTO = service.createFlight(request);
        var uri = uriBuilder.path("/flights/{flightId}").buildAndExpand(flightDTO.id()).toUri();
        return ResponseEntity.created(uri).body(flightDTO);
    }

    @PutMapping("/{flightId}")
    public ResponseEntity<FlightDTO> updateFlight(
            @PathVariable Long flightId,
            @RequestBody @Valid UpdateFlightRequest request
    ) {
        return ResponseEntity.ok(service.updateFlight(request, flightId));
    }

    @DeleteMapping("/{flightId}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long flightId) {
        service.deleteFlight(flightId);
        return ResponseEntity.noContent().build();
    }
}