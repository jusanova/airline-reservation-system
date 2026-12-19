package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.city.*;
import com.learning.airline_reservation_system.persistence.dtos.city.*;
import com.learning.airline_reservation_system.application.services.city.CityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/cities")
@RequiredArgsConstructor
public class CityController {

    private final CityService service;

    @GetMapping("/{cityId}")
    public ResponseEntity<CityDTO> getCityById(@PathVariable Long cityId) {
        return ResponseEntity.ok(service.getCityById(cityId));
    }

    @GetMapping
    public ResponseEntity<List<CityDTO>> getCities(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Long countryId
    ) {
        return ResponseEntity.ok(service.search(name, code, countryId));
    }

    @PostMapping
    public ResponseEntity<CityDTO> createCity(
            @Valid @RequestBody CreateCityRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        CityDTO cityDTO = service.createCity(request);
        var uri = uriBuilder.path("/cities/{cityId}").buildAndExpand(cityDTO.id()).toUri();
        return ResponseEntity.created(uri).body(cityDTO);
    }

    @PutMapping("/{cityId}")
    public ResponseEntity<CityDTO> updateCity(
            @Valid @RequestBody UpdateCityRequest request,
            @PathVariable Long cityId
    ) {
        return ResponseEntity.ok(service.updateCity(request, cityId));
    }

    @PutMapping("/{cityId}/country")
    public ResponseEntity<CityDTO> changeCountry(
            @PathVariable Long cityId,
            @Valid @RequestBody ChangeCityCountryRequest request
    ) {
        return ResponseEntity.ok(service.changeCountry(request, cityId));
    }

    @PutMapping("/{cityId}/timezone")
    public ResponseEntity<CityDTO> changeTimezone(
            @PathVariable Long cityId,
            @Valid @RequestBody ChangeCityTimezoneRequest request
    ) {
        return ResponseEntity.ok(service.changeTimezone(request, cityId));
    }

    @DeleteMapping("/{cityId}")
    public ResponseEntity<Void> deleteCity(@PathVariable Long cityId) {
        service.deleteCityById(cityId);
        return ResponseEntity.noContent().build();
    }
}
