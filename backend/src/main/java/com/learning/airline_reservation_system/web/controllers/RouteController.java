package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.route.CreateRouteRequest;
import com.learning.airline_reservation_system.persistence.dtos.route.RouteDTO;
import com.learning.airline_reservation_system.application.services.route.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {


    private final RouteService service;

    @GetMapping("/{routeId}")
    public ResponseEntity<RouteDTO> getRouteById(@PathVariable Long routeId) {
        return ResponseEntity.ok(service.getRouteById(routeId));
    }

    @GetMapping
    public ResponseEntity<List<RouteDTO>> getRoutes(
            @RequestParam(required = false, name = "originAirportCode") String originAirportCode,
            @RequestParam(required = false, name = "destinationAirportCode") String destinationAirportCode
    ) {
        return ResponseEntity.ok(service.search(originAirportCode, destinationAirportCode));
    }

    @PostMapping
    public ResponseEntity<RouteDTO> createRoute(
            @RequestBody @Valid CreateRouteRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        RouteDTO routeDTO = service.createRoute(request);
        var uri = uriBuilder.path("/routes/{routeId}").buildAndExpand(routeDTO.id()).toUri();
        return ResponseEntity.created(uri).body(routeDTO);
    }

    @DeleteMapping("/{routeId}")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long routeId) {
        service.deleteRoute(routeId);
        return ResponseEntity.noContent().build();
    }
}
