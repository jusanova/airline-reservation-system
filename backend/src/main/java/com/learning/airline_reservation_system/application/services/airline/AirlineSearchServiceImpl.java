package com.learning.airline_reservation_system.application.services.airline;

import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import com.learning.airline_reservation_system.persistence.repositories.AirlineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AirlineSearchServiceImpl implements AirlineSearchService {

    private final AirlineRepository repository;

    @Override
    public List<Airline> search(String name, String iata, String icao, Long countryId) {
        name = (name != null && !name.isBlank()) ? name.trim() : null;
        iata = (iata != null && !iata.isBlank()) ? iata.trim() : null;
        icao = (icao != null && !icao.isBlank()) ? icao.trim() : null;


        if (countryId != null && name != null) {
            return findAirlineByCountryAndName(countryId, name);
        }

        if (name != null) {
            return findAirlineByName(name);
        }

        if (iata != null) {
            return findAirlineByIata(iata);
        }

        if (icao != null) {
            return findAirlineByIcao(icao);
        }

        if (countryId != null) {
            return findAirlineByCountry(countryId);
        }

        return List.of();
    }

    private List<Airline> findAirlineByCountryAndName(Long countryId, String name) {
        return repository.findByCountryIdAndNameIgnoreCase(countryId, name);
    }

    private List<Airline> findAirlineByName(String name) {
        return repository.findByNameIgnoreCase(name);
    }

    private List<Airline> findAirlineByIata(String iata) {
        return repository.findByIataIgnoreCase(iata).stream()
                .toList();
    }

    private List<Airline> findAirlineByIcao(String icao) {
        return repository.findByIcaoIgnoreCase(icao).stream()
                .toList();
    }

    private List<Airline> findAirlineByCountry(Long countryId) {
        return repository.findByCountryId(countryId);
    }
}
