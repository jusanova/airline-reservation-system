package com.learning.airline_reservation_system.application.services.flight.location;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import com.learning.airline_reservation_system.persistence.repositories.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LocationResolverImpl implements LocationResolver {

    private final AirportRepository airportRepository;

    @Override
    public List<String> resolveToAirportCodes(String value) {
        String v = value.trim();

        Optional<Airport> airport = airportRepository.findByIataIgnoreCase(v);
        if (airport.isPresent()) {
            return List.of(airport.get().getIata());
        }

        List<Airport> byCityCode = airportRepository.findByCityCodeIgnoreCase(v);
        if (!byCityCode.isEmpty()) {
            return byCityCode.stream().map(Airport::getIata).toList();
        }

        List<Airport> byCityName = airportRepository.findByCityNameIgnoreCase(v);
        if (!byCityName.isEmpty()) {
            return byCityName.stream().map(Airport::getIata).toList();
        }

        List<Airport> byCountryCode = airportRepository.findByCountryCodeIgnoreCase(v);
        if (!byCountryCode.isEmpty()) {
            return byCountryCode.stream().map(Airport::getIata).toList();
        }

        List<Airport> byCountryName = airportRepository.findByCountryNameIgnoreCase(v);
        if (!byCountryName.isEmpty()) {
            return byCountryName.stream().map(Airport::getIata).toList();
        }

        throw new IllegalArgumentException("Unknown location: " + value);
    }
}
