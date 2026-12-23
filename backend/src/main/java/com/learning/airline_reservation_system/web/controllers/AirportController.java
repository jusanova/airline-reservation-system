package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.airport.AirportDTO;
import com.learning.airline_reservation_system.persistence.dtos.airport.ChangeAirportCityRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.CreateAirportRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.UpdateAirportRequest;
import com.learning.airline_reservation_system.application.services.airport.AirportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/airports")
@RequiredArgsConstructor
public class AirportController {

    private final AirportService service;

    @GetMapping("/suggest")
    public ResponseEntity<List<AirportDTO>> suggest(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "limit", defaultValue = "8") int limit
    ) {
        return ResponseEntity.ok(service.suggest(query, limit));
    }

    @GetMapping("/{airportId}")
    public ResponseEntity<AirportDTO> getAirportById(@PathVariable Long airportId) {
        return ResponseEntity.ok(service.getAirportById(airportId));
    }

    @GetMapping
    public ResponseEntity<List<AirportDTO>> search(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "iata", required = false) String iata,
            @RequestParam(name = "icao", required = false) String icao,
            @RequestParam(name = "cityId", required = false) Long cityId,
            @RequestParam(name = "countryId", required = false) Long countryId
    ) {
        return ResponseEntity.ok(service.search(name, iata, icao, cityId, countryId));
    }

    @PostMapping
    public ResponseEntity<AirportDTO> createAirport(
            @Valid @RequestBody CreateAirportRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        AirportDTO airportDTO = service.createAirport(request);
        var uri = uriBuilder.path("/airports/{airportId}").buildAndExpand(airportDTO.id()).toUri();
        return ResponseEntity.created(uri).body(airportDTO);
    }

    @PutMapping("/{airportId}")
    public ResponseEntity<AirportDTO> updateAirport(
            @Valid @RequestBody UpdateAirportRequest request,
            @PathVariable Long airportId
    ) {
        return ResponseEntity.ok(service.updateAirport(request, airportId));
    }

    @PutMapping("/{airportId}/city")
    public ResponseEntity<AirportDTO> changeCity(
            @PathVariable Long airportId,
            @Valid @RequestBody ChangeAirportCityRequest request
    ) {
        return ResponseEntity.ok(service.changeCity(airportId, request));
    }

    @DeleteMapping("/{airportId}")
    private ResponseEntity<Void> deleteAirport(@PathVariable Long airportId) {
        service.deleteAirport(airportId);
        return ResponseEntity.noContent().build();
    }
}
