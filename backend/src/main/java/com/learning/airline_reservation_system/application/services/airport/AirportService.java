package com.learning.airline_reservation_system.application.services.airport;

import com.learning.airline_reservation_system.persistence.dtos.airport.AirportDTO;
import com.learning.airline_reservation_system.persistence.dtos.airport.ChangeAirportCityRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.CreateAirportRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.UpdateAirportRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.*;
import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import com.learning.airline_reservation_system.persistence.entities.city.City;
import com.learning.airline_reservation_system.persistence.repositories.AirportRepository;
import com.learning.airline_reservation_system.persistence.repositories.CityRepository;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.AirportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class AirportService {

    private static final String AIRPORT_NOT_FOUND = "Airport not found";
    private static final String CITY_NOT_FOUND = "City not found";

    private final AirportRepository airportRepository;
    private final CityRepository cityRepository;

    private final AirportSearchService searchService;
    private final AirportMapper mapper;


    public AirportDTO getAirportById(Long id) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRPORT_NOT_FOUND));
        return mapper.toDto(airport);
    }


    @Transactional(readOnly = true)
    public List<AirportDTO> suggest(String query, int limit) {
        if (query == null) {
            return List.of();
        }
        // strip LIKE wildcards so user input is matched literally
        String term = query.trim().toLowerCase().replaceAll("[%_\\\\]", "");
        if (term.length() < 2) {
            return List.of();
        }
        int size = Math.max(1, Math.min(limit, 20));
        return airportRepository.suggest(term, term + "%", "%" + term + "%", PageRequest.of(0, size)).stream()
                .map(mapper::toDto)
                .toList();
    }

    public List<AirportDTO> search(String name, String iata, String icao, Long cityId, Long countryId) {
        return searchService.search(name, iata, icao, cityId, countryId).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public AirportDTO createAirport(CreateAirportRequest request) {
        if (airportRepository.existsByIataOrIcao(request.iata(), request.icao())) {
            throw new ResourceAlreadyExists("Airport already exists");
        }

        City city = cityRepository.findById(request.cityId())
                .orElseThrow(() -> new ResourceNotFoundException(CITY_NOT_FOUND));

        Airport airport = mapper.createEntityFromDto(request);
        airport.setCity(city);

        return mapper.toDto(airportRepository.save(airport));
    }


    @Transactional
    public AirportDTO updateAirport(UpdateAirportRequest request, Long id) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRPORT_NOT_FOUND));

        if (!airport.getIata().equals(request.iata())) {
            validateUnique(() -> airportRepository.findByIataIgnoreCase(request.iata()), id);
        }

        if (!airport.getIcao().equals(request.icao())) {
            validateUnique(() -> airportRepository.findByIcaoIgnoreCase(request.icao()), id);
        }

        mapper.updateEntityFromDto(request, airport);
        return mapper.toDto(airport);
    }


    @Transactional
    public AirportDTO changeCity(Long id, ChangeAirportCityRequest request) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRPORT_NOT_FOUND));

        City city = cityRepository.findById(request.cityId())
                .orElseThrow(() -> new ResourceNotFoundException(CITY_NOT_FOUND));

        airport.setCity(city);
        return mapper.toDto(airport);
    }


    @Transactional
    public void deleteAirport(Long id) {
        if (!airportRepository.existsById(id)) {
            throw new ResourceNotFoundException(AIRPORT_NOT_FOUND);
        }
        airportRepository.deleteById(id);
    }


    private void validateUnique(Supplier<Optional<Airport>> finder, Long id) {
        finder.get().ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResourceAlreadyExists("Airport already exist, ID: " + existing.getId());
            }
        });
    }
}
