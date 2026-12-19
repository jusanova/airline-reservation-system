package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.persistence.dtos.timezone.CreateTimezoneRequest;
import com.learning.airline_reservation_system.persistence.dtos.timezone.TimezoneDTO;
import com.learning.airline_reservation_system.persistence.dtos.timezone.UpdateTimezoneRequest;
import com.learning.airline_reservation_system.application.services.timezone.TimezoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/timezones")
@RequiredArgsConstructor
public class TimezoneController {

    private final TimezoneService service;

    @GetMapping("/{timezoneId}")
    public ResponseEntity<TimezoneDTO> getTimezoneById(@PathVariable Long timezoneId) {
        return ResponseEntity.ok(service.getTimezoneById(timezoneId));
    }


    @GetMapping
    public ResponseEntity<List<TimezoneDTO>> getTimezones(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "utcOffsetMinutes", required = false) Short utcOffsetMinutes
    ) {
        return ResponseEntity.ok(service.search(name, utcOffsetMinutes));
    }


    @PostMapping
    public ResponseEntity<TimezoneDTO> createTimezone(
            @Valid @RequestBody CreateTimezoneRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        TimezoneDTO timezoneDTO = service.createTimezone(request);
        var uri = uriBuilder.path("/timezones/timezoneId}").buildAndExpand(timezoneDTO.id()).toUri();
        return ResponseEntity.created(uri).body(timezoneDTO);
    }


    @PutMapping("{timezoneId}")
    public ResponseEntity<TimezoneDTO> updateTimezone(
            @Valid @RequestBody UpdateTimezoneRequest request,
            @PathVariable Long timezoneId
    ) {
        return ResponseEntity.ok(service.updateTimezone(request, timezoneId));
    }


    @DeleteMapping("{timezoneId}")
    public ResponseEntity<Void> deleteTimezone(@PathVariable Long timezoneId) {
        service.deleteTimezone(timezoneId);
        return ResponseEntity.noContent().build();
    }
}
