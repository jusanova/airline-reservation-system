package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.aircraft.AircraftDTO;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.CreateAircraftRequest;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.UpdateAircraftRequest;
import com.learning.airline_reservation_system.application.services.aircraft.AircraftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/aircrafts")
@RequiredArgsConstructor
public class AircraftController {

    private final AircraftService service;


    @GetMapping("/{aircraftId}")
    public ResponseEntity<AircraftDTO> getAircraftById(@PathVariable Long aircraftId) {
        return ResponseEntity.ok(service.getAircraftById(aircraftId));
    }


    @GetMapping
    public ResponseEntity<List<AircraftDTO>> getAircrafts(
            @RequestParam(name = "model", required = false) String model,
            @RequestParam(name = "manufacturer", required = false) String manufacturer,
            @RequestParam(name = "capacity", required = false) Integer capacity
    ) {
        return ResponseEntity.ok(service.search(model, manufacturer, capacity));
    }


    @PostMapping
    public ResponseEntity<AircraftDTO> createAircraft(
            @Valid @RequestBody CreateAircraftRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        AircraftDTO aircraftDTO = service.createAircraft(request);
        var uri = uriBuilder.path("/aircrafts/{aircraftId}").buildAndExpand(aircraftDTO.id()).toUri();
        return ResponseEntity.created(uri).body(aircraftDTO);
    }


    @PutMapping("/{aircraftId}")
    public ResponseEntity<AircraftDTO> updateAircraft(
            @Valid @RequestBody UpdateAircraftRequest request,
            @PathVariable Long aircraftId
    ) {
        return ResponseEntity.ok().body(service.updateAircraft(request, aircraftId));
    }


    @DeleteMapping("/{aircraftId}")
    public ResponseEntity<Void> deleteAircraft(@PathVariable Long aircraftId) {
        service.deleteAircraft(aircraftId);
        return ResponseEntity.noContent().build();
    }
}
