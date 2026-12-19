package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.country.CountryDTO;
import com.learning.airline_reservation_system.persistence.dtos.country.CreateCountryRequest;
import com.learning.airline_reservation_system.persistence.dtos.country.UpdateCountryRequest;
import com.learning.airline_reservation_system.application.services.country.CountryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;


@RestController
@RequestMapping("/countries")
@RequiredArgsConstructor
public class CountryController {

    private final CountryService service;


    @GetMapping("/{countryId}")
    public ResponseEntity<CountryDTO> getCountryById(@PathVariable Long countryId) {
        return ResponseEntity.ok(service.getCountryById(countryId));
    }


    @GetMapping
    public ResponseEntity<List<CountryDTO>> getCountries(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "code", required = false) String code
    ) {
        return ResponseEntity.ok(service.search(name, code));
    }


    @PostMapping
    public ResponseEntity<CountryDTO> createCountry(
            @Valid @RequestBody CreateCountryRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        CountryDTO countryDTO = service.createCountry(request);
        var uri = uriBuilder.path("/countries/{countryId}")
                .buildAndExpand(countryDTO.id())
                .toUri();
        return ResponseEntity.created(uri).body(countryDTO);
    }


    @PutMapping("/{countryId}")
    public ResponseEntity<CountryDTO> updateCountry(
            @Valid @RequestBody UpdateCountryRequest request,
            @PathVariable Long countryId
    ) {
        return ResponseEntity.ok(service.updateCountry(request, countryId));
    }


    @DeleteMapping("/{countryId}")
    public ResponseEntity<Void> deleteCountry(@PathVariable Long countryId) {
        service.deleteCountryById(countryId);
        return ResponseEntity.noContent().build();
    }
}
