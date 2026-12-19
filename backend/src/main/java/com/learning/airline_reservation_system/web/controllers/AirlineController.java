package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.airline.AirlineDTO;
import com.learning.airline_reservation_system.persistence.dtos.airline.ChangeAirlineCountryRequest;
import com.learning.airline_reservation_system.persistence.dtos.airline.CreateAirlineRequest;
import com.learning.airline_reservation_system.persistence.dtos.airline.UpdateAirlineRequest;
import com.learning.airline_reservation_system.application.services.airline.AirlineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/airlines")
@RequiredArgsConstructor
public class AirlineController {

    private final AirlineService service;

    @GetMapping("/{airlineId}")
    public ResponseEntity<AirlineDTO> getAirlineById(@PathVariable Long airlineId) {
        return ResponseEntity.ok(service.getAirlineById(airlineId));
    }

    @GetMapping
    public ResponseEntity<List<AirlineDTO>> getAirlines(
           @RequestParam(required = false, name = "name") String name,
           @RequestParam(required = false, name = "iata") String iata,
           @RequestParam(required = false, name = "icao") String icao,
           @RequestParam(required = false, name = "countryId") Long countryId
    ) {
        return ResponseEntity.ok(service.search(name, iata, icao, countryId));
    }

    @PostMapping
    public ResponseEntity<AirlineDTO> createAirline(
            @RequestBody @Valid CreateAirlineRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        AirlineDTO airlineDTO = service.createAirline(request);
        var uri = uriBuilder.path("/airlines/{airlineId}").buildAndExpand(airlineDTO.id()).toUri();
        return ResponseEntity.created(uri).body(airlineDTO);
    }

    @PutMapping("/{airlineId}")
    public ResponseEntity<AirlineDTO> updateAirline(
            @RequestBody @Valid UpdateAirlineRequest request,
            @PathVariable Long airlineId
    ) {
        return ResponseEntity.ok(service.updateAirline(request, airlineId));
    }

    @PutMapping("/{airlineId}/country")
    public ResponseEntity<AirlineDTO> changeCountry(
            @RequestBody @Valid ChangeAirlineCountryRequest request,
            @PathVariable Long airlineId
    ) {
        return ResponseEntity.ok(service.changeCountry(request, airlineId));
    }

    @DeleteMapping("/{airlineId}")
    public ResponseEntity<Valid> deleteAirline(@PathVariable Long airlineId) {
        service.deleteAirline(airlineId);
        return ResponseEntity.noContent().build();
    }
}
