package com.learning.airline_reservation_system.application.services.airport;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import com.learning.airline_reservation_system.persistence.repositories.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AirportSearchServiceImpl implements AirportSearchService {

    private final AirportRepository repository;

    @Override
    public List<Airport> search(String name, String iata, String icao, Long cityId, Long countryId) {
        name = (name != null && !name.isBlank()) ? name.trim() : null;
        iata = (iata != null && !iata.isBlank()) ? iata.trim() : null;
        icao = (icao != null && !icao.isBlank()) ? icao.trim() : null;

        if (name != null) {
            return findAirportByName(name);
        }

        if (iata != null) {
            return findAirportByIATA(iata.trim());
        }

        if (icao != null) {
            return findAirportByICAO(icao.trim());
        }

        if (cityId != null) {
            return findAirportByCity(cityId);
        }

        if (countryId != null) {
            return findAirportByCountry(countryId);
        }

        return List.of();
    }

    private List<Airport> findAirportByName(String name) {
        return repository.findByNameIgnoreCase(name);
    }

    private List<Airport> findAirportByIATA(String iata) {
        return repository.findByIataIgnoreCase(iata).stream()
                .toList();
    }

    private List<Airport> findAirportByICAO(String icao) {
        return repository.findByIcaoIgnoreCase(icao).stream()
                .toList();
    }

    private List<Airport> findAirportByCity(Long cityId) {
        return repository.findByCityId(cityId);
    }

    private List<Airport> findAirportByCountry(Long countryId) {
        return repository.findByCountryId(countryId);
    }
}
